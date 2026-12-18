# 11. Phoenix and sim internals

How the Talon FX IO and the simulated motor controller work, line by line. Read [page 2](02-concepts.md)
first. Paths are relative to `starforge-lib/src/main/java/org/team11785/starforge/`.

## Talon FX side

### Building the configuration

`TalonFXConfigFactory` turns Starforge records into one `TalonFXConfiguration`:

| Step | What it sets | Evidence |
| --- | --- | --- |
| Motor output | `Inverted` from `leaderInverted`, `NeutralMode` Brake/Coast from `brakeWhenIdle` | `TalonFXConfigFactory.java:51` |
| Current limits | Stator and supply limits per motor, both enabled | `applyCurrentLimits` |
| Feedback | `SensorToMechanismRatio` from `MechanismUnits` | `:38` |
| Slot 0 | kP, kD, kV, kA × units per mechanism rotation; kS, kG unchanged (volts) | `:71-76` |
| Gravity type | `Elevator_Static` (elevator) or `Arm_Cosine` (pivot) | `ElevatorIOTalonFX`, `PivotIOTalonFX` |
| Motion Magic | Cruise velocity, acceleration, jerk in mechanism rotations; Expo kV/kA from the gains | `:84-90` |
| Soft limits | Enabled only when both limits are finite | `:95` |

Rollers and flywheels use `velocity(...)`, which skips Motion Magic and soft limits. A follower
gets only motor output and current limits (`follower(...)`).

### The motor group

`TalonFXMotorGroup` (`hardware/phoenix/TalonFXMotorGroup.java`) owns the leader and an optional
follower:

1. Applies the configuration with up to 5 tries of 0.25 s each (`PhoenixRetry.java:8`). If all fail
   it gives up silently.
2. Creates a `TalonFXFollower` (follows the leader with `MotorAlignmentValue.Aligned` or `Opposed`,
   `TalonFXFollower.java:31`) or a `NoFollower` that always reports connected.
3. Builds the `VoltageOut`, `VelocityVoltage`, `NeutralOut` and Motion Magic requests once. Each
   `run...` call only changes the request's value.
4. Sets update rates: position, velocity and voltage at `controlSignalHz`; current and temperature
   at `healthSignalHz`; then `optimizeBusUtilizationForAll` turns every other signal off
   (`:145-147`).
5. Registers all six signals with `PhoenixSignals` under the bus name (`:148`).

`leaderConnected()` is true while every signal is good, with a 0.5 s falling-edge debounce (`:29`),
so one missed frame does not flag a disconnect.

### Trapezoid or Expo

`MotionMagicRequests.forShape` picks `MotionMagicTrapezoidRequest` (`MotionMagicVoltage`) or
`MotionMagicExpoRequest` (`MotionMagicExpoVoltage`), both with FOC from `PhoenixSettings.useFoc`.

## Sim side

### The motor driver

`SimMotorDriver.advanceOneLoop()` (`mechanism/sim/SimMotorDriver.java:49-56`) runs
`stepsPerLoop` sub-steps (20 by default, `SimStepping.java:9`). Each one calls `limitedVolts`
(`:88-96`):

```java
double requested = activeControl.volts(position, velocity, stepSeconds);
double withinLimits = softLimits.limitVolts(requested, position);
double withinCurrent = currentClamp.clamp(withinLimits, velocity);
double batteryVolts = battery.volts();
return MathUtil.clamp(withinCurrent, -batteryVolts, batteryVolts);
```

then gives the result to the plant and steps it.

| Limit | Rule | Evidence |
| --- | --- | --- |
| Soft limit | 0 V when pushing further past a limit | `SoftLimits.java:13`; test `softLimitStopsFullVoltageAtTheTop` |
| Stator current | Voltage within back-EMF ± limit × winding resistance | `StatorCurrentClamp.java:25`; test `statorCurrentStaysWithinTheLimit` |
| Battery | Voltage within ± battery volts | `SimMotorDriver.java:95` |

Reported currents: stator current is split evenly over the motors; supply current per motor is
stator × |applied volts| / battery volts (`:85`); follower stator current is the same as the
leader's when there are two or more motors (`:80`). Temperatures are not simulated and stay 0.

### Control modes

| Mode | Volts | Evidence |
| --- | --- | --- |
| `NeutralControl` | 0 | `NeutralControl.java` |
| `VoltageControl` | the requested volts | `VoltageControl.java` |
| `VelocityControl` | kP·(target − v) + kS·sign(target) + kV·target | `VelocityControl.java:23` |
| `ProfiledPositionControl` | kP·(setpoint − x) + kD·(setpoint v − v) + feedforward on the setpoint | `ProfiledPositionControl.java:35` |

The feedforward is `MechanismFeedforward.volts` (`mechanism/model/MechanismFeedforward.java:21`),
with `ConstantGravity` for the elevator and `CosineGravity` for the pivot (in `ElevatorIOSim` and
`PivotIOSim`).

`use(control)` only restarts a mode when it changes (`SimMotorDriver.java:43`), so a new goal on a
running profile continues from the current setpoint like a Talon.

### Plants and gravity

| Plant | WPILib class | Gravity |
| --- | --- | --- |
| `ElevatorPlant` | `ElevatorSim`, WPILib gravity off | kG voltage from `FeedforwardFromModel.elevator`, subtracted from the input (`ElevatorPlant.java:42`) |
| `ArmPlant` | `SingleJointedArmSim`, WPILib gravity off | kG × cos(angle), using the real mass and center of mass (`ArmPlant.java:48`) |
| `FlywheelPlant` | `RungeKuttaFlywheelSim` | none |
| `RollerPlant` | `RungeKuttaDCMotorSim` | none |

Gravity as an equivalent voltage is exact for a DC motor and lets the elevator mast lean
(`ElevatorPlant.java` class Javadoc). The Runge-Kutta sims override `updateX` with
`NumericalIntegration.rkdp`, so they need no native code.

### Profiles in sim

| Shape | Class | Difference from the Talon |
| --- | --- | --- |
| Trapezoid | `TrapezoidSetpoints` (WPILib `TrapezoidProfile`, recomputed every step) | ignores jerk (`MotionConstraints.java:9`) |
| Expo | `ExponentialSetpoints` (WPILib `ExponentialProfile.Constraints.fromCharacteristics`) | ignores the cruise-velocity cap (`ExponentialSetpoints.java:10`); uses the battery voltage at construction as max volts |

### Battery

`SimEnvironment.nominal()` uses `NominalBattery` (always 12 V) and `SimStepping.talonRate()`
(`SimEnvironment.java:6`). On a robot sim with a battery model, build
`new SimEnvironment(new RobotControllerBattery(), SimStepping.talonRate())` so motors see the
sagging voltage.

!!! note "Not modelled"
    Supply current limits, motor temperature, CAN latency, backlash and friction. The plants have
    no friction, so in sim kS only adds voltage. The sim is only as good as the mass, inertia and reduction in the
    config.
