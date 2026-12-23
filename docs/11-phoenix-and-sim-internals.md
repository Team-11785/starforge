# 11. Phoenix and sim internals

How the Talon FX IO and the simulated motor controller work, line by line. Read [page 2](02-concepts.md)
first. Paths are relative to `starforge-lib/src/main/java/org/team11785/starforge/`.

## Talon FX side

### Building the configuration

`TalonFXConfigFactory` turns Starforge records into one `TalonFXConfiguration`:

| Step | What it sets | Evidence |
| --- | --- | --- |
| Motor output | `Inverted` from `leaderInverted`, `NeutralMode` Brake/Coast from `brakeWhenIdle` | `TalonFXConfigFactory.java:51` |
| Current limits | Stator and supply limits per motor, both enabled; the supply lower limit and time; torque-current peak ± stator | `applyCurrentLimits` |
| Feedback | `SensorToMechanismRatio` from `MechanismUnits`; a CANcoder pivot uses `PivotCANcoderFeedback` | `base` |
| Slots 0-2 | kP, kD, kV, kA × units per mechanism rotation; kS, kG unchanged; one slot per elevator stage | `fillSlot` |
| Gravity type | `Elevator_Static` (elevator) or `Arm_Cosine` (pivot) | `ElevatorIOTalonFX`, `PivotIOTalonFX` |
| Motion Magic | Cruise velocity, acceleration, jerk in mechanism rotations; Expo kV/kA from the gains | `fillMotionMagic` |
| Soft limits | Enabled only when both limits are finite | `fillSoftLimits` |

Rollers and flywheels use `velocity(...)`, which skips Motion Magic and soft limits. A follower
gets only motor output and current limits (`follower(...)`).

### The motor group

`TalonFXMotorGroup` (`hardware/phoenix/TalonFXMotorGroup.java`) owns the leader and an optional
follower:

1. Applies the configuration with up to 5 tries of 0.25 s each (`PhoenixRetry`). If all fail it
   raises an alert naming the device (`AlertRetryFailureAlarm`). A pivot CANcoder and a CANrange
   piece sensor are configured the same way (`CANcoderConfigurationAttempt`,
   `CANrangeConfigurationAttempt`).
2. Creates a `TalonFXFollower` (follows the leader with `MotorAlignmentValue.Aligned` or `Opposed`,
   `TalonFXFollower.java:31`) or a `NoFollower` that always reports connected.
3. Builds the `VoltageOut`, `VelocityVoltage`, `NeutralOut` and Motion Magic requests once. Each
   `run...` call only changes the request's value.
4. Sets update rates: position, velocity and voltage at `controlSignalHz`; current and temperature
   at `healthSignalHz`; then `optimizeBusUtilizationForAll` turns every other signal off
   (`:162-164`).
5. Registers all six signals with `PhoenixSignals` under the bus name (`:165`).

`leaderConnected()` is true while every signal is good, with a 0.5 s falling-edge debounce (`:29`),
so one missed frame does not flag a disconnect.

### Trapezoid or Expo

`MotionMagicRequests.forShape(shape, output, useFoc)` picks `MotionMagicTrapezoidRequest`
(`MotionMagicVoltage`) or `MotionMagicExpoRequest` (`MotionMagicExpoVoltage`), or with
`ControlOutput.TORQUE_CURRENT_FOC` the `...TorqueCurrentFOC` versions. Each `toward(rotations,
slot)` call picks the gain slot, which is how a staged elevator switches kG with height
(`ElevatorIOTalonFX`). Velocity requests work the same way (`VelocityRequests`).

### Changing settings on a running Talon

`TalonFXLiveConfig` applies one slot (`useGains`) or the Motion Magic constraints (`useMotion`)
with a timeout of 0, so the robot loop does not wait. A failed apply is not retried or reported
*(inferred from the Phoenix API: the call returns a status code that is ignored)*.

## Sim side

### The motor driver

`SimMotorDriver.advanceOneLoop()` (`mechanism/sim/SimMotorDriver.java:53`) runs `stepsPerLoop`
sub-steps (20 by default, `SimStepping.java:9`). Each one calls `limitedVolts` (`:97`):

```java
double requested = activeControl.volts(position, plant.velocity(), stepSeconds);
double withinLimits =
    softLimitsEnabled ? softLimits.limitVolts(requested, position) : requested;
double batteryVolts = battery.volts();
double withinStator = statorClamp.clamp(withinLimits);
double withinSupply = supplyClamp.clamp(withinStator, batteryVolts, stepSeconds);
return Math.max(-batteryVolts, Math.min(batteryVolts, withinSupply));
```

then gives the result to the plant and steps it.

| Limit | Rule | Evidence |
| --- | --- | --- |
| Soft limit | 0 V when pushing further past a limit; off while homing | `SoftLimits.java:13`; test `softLimitStopsFullVoltageAtTheTop` |
| Stator current | Voltage within back-EMF ± limit × winding resistance | `StatorCurrentClamp.java`; test `statorCurrentStaysWithinTheLimit` |
| Supply current | Largest voltage with V·(V − back-EMF)/R ≤ limit × battery volts; the lower limit after its time | `SupplyCurrentClamp.java`; `SupplyCurrentClampTest` |
| Battery | Voltage within ± battery volts | `SimMotorDriver.java:107` |

Reported currents: stator current is split evenly over the motors; supply current per motor is
stator × |applied volts| / battery volts (`:93`); follower stator current is the same as the
leader's when there are two or more motors (`:88`). Temperatures are not simulated and stay 0.

`resetPosition` moves a sensor offset, like the Talon's `setPosition`; the plant does not move.

### Control modes

| Mode | Volts | Evidence |
| --- | --- | --- |
| `NeutralControl` (brake) | 0: the windings are shorted, so back-EMF brakes | `NeutralControl.java`; `NeutralModeTest` |
| `CoastControl` | the back-EMF, so no current flows | `CoastControl.java`; `NeutralModeTest` |
| `VoltageControl` | the requested volts | `VoltageControl.java` |
| `VelocityControl` | kP·(target − v) + kS·sign(target) + kV·target | `VelocityControl.java` |
| `ProfiledPositionControl` | kP·(setpoint − x) + kD·(setpoint v − v) + feedforward on the setpoint | `ProfiledPositionControl.java` |
| `TorqueCurrentControl` | wraps another mode whose output is amps per motor: I·R + back-EMF | `TorqueCurrentControl.java`; `TorqueCurrentControlTest` |

`SimOutputs.neutral(brakeWhenIdle, plant)` picks brake or coast from the config. Gains are read
through a `LiveGains` holder each step, so `useGains` (live tuning) takes effect at once. The
elevator's feedforward is a `StagedElevatorFeedforward` (kS, kG, kA of the stage at the measured
height); the pivot's is `MechanismFeedforward` with `CosineGravity`.

`use(control)` only restarts a mode when it changes (`SimMotorDriver.java:41`), so a new goal on a
running profile continues from the current setpoint like a Talon. `useMotion` swaps the profile's
constraints mid-move.

### Plants

Every plant is a `MotorPlant`: a one-degree-of-freedom DC motor and load, stepped with a 4th-order
Runge-Kutta in plain Java (no WPILib sim, so no JNI).

```text
effort = Kt·n·(V − back-EMF)/R − load(x) − friction(v)       back-EMF = v·n/Kv
acceleration = effort / inertia(x)
```

`n` is motor radians per mechanism unit (reduction / drum radius, or the reduction).

| Plant | Inertia | Load |
| --- | --- | --- |
| `ElevatorPlant` | moving mass × r² (per stage with `StagedMass`) | `ElevatorGravityLoad`: m·g·sin(mast angle) |
| `ArmPlant` | moment of inertia | `ArmGravityLoad`: m·r·((g + a_z)·cos(θ + frame) − a_x·sin(θ + frame)) |
| `SpinningPlant` (roller, flywheel) | moment of inertia | none |

Hard stops at the travel limits stop the plant; a mechanism pushing a stop draws V/R (stall), which
is what homing detects (`HardStopHomingTest`).

**Friction** (`SimFriction`, in volts like kS): Coulomb against the motion plus viscous × speed.
While the net drive is below the Coulomb level the plant does not move (stiction). Tests:
`MotorPlantTest`.

**Mismatch** (`PlantMismatch`): the plant's mass or inertia and its kV are scaled, so the
feedforward is wrong and feedback must work (`RealisticPlantStepTest`).

**Mount coupling** (`MountMotion`): a pivot on a carriage gets `ElevatorIOSim.carriageMotion()`; a
wrist on an arm gets `PivotIOSim.armFrame()`. Gravity uses the parent's angle (world horizontal) and
the parent's acceleration (`MountCouplingTest`).

**Boot offset**: `SimPlantOptions.bootPositionOffset` starts the plant away from the configured boot
position. A rotor sensor still reads the configured value; a CANcoder pivot reads the truth
(`PivotEncoderSimTest`).

### Profiles in sim

| Shape | Class | Difference from the Talon |
| --- | --- | --- |
| Trapezoid | `TrapezoidSetpoints` (WPILib `TrapezoidProfile`, recomputed every step) | ignores jerk (`MotionConstraints.java:9`) |
| Expo | `ExponentialSetpoints` (WPILib `ExponentialProfile.Constraints.fromCharacteristics`) | ignores the cruise-velocity cap (`ExponentialSetpoints.java:10`); uses the battery voltage at construction as max volts |

### Battery

`SimEnvironment.nominal()` uses `NominalBattery` (always 12 V) and `SimStepping.talonRate()`
(`SimEnvironment.java:6`). On a robot sim with a battery model, build
`new SimEnvironment(new DrivetrainBattery(), SimStepping.talonRate())`: the mechanisms then see the
drive's sagging voltage and pull it down themselves (`SimMotorDriver` is an `ElectricalLoad`).
`RobotControllerBattery` only reads the voltage.

!!! note "Not modelled"
    Motor temperature, CAN latency, backlash and the Talon's jerk. Friction and mismatch are off by
    default (`SimPlantOptions.IDEAL`), so kS only adds voltage unless you add `SimFriction`. The
    sim is only as good as the mass, inertia and reduction in the config.
