# 2. Concepts

These are the ideas behind every mechanism in Starforge. Each section is short. Read them in
order.

## 1. The IO layer

Every mechanism is split in two:

| Layer | Class (elevator example) | Knows about |
| --- | --- | --- |
| Subsystem | `Elevator` | Goals, limits, "am I there yet?", logging |
| IO | `ElevatorIO` | Motors and sensors only |

The subsystem never talks to a motor. It calls its IO:

```java
io.updateInputs(inputs);          // read sensors into a plain object
Logger.processInputs("Elevator", inputs);
io.runToHeight(goalMeters);       // ask the hardware to move
```

`inputs` is an `ElevatorIOInputs` object: fields like `positionMeters`, `appliedVolts`,
`statorCurrentAmps`. It is marked `@AutoLog`, so AdvantageKit generates
`ElevatorIOInputsAutoLogged`, which knows how to write itself to the log.

## 2. Logging and deterministic replay

AdvantageKit writes every input to a `.wpilog` file on the robot. Later, on a laptop, you can
**replay** the log: the robot code runs again, but the inputs come from the file instead of the
hardware.

The rule that makes this work: **all decisions are made from logged inputs only.** If code reads a
sensor directly, or reads the clock, replay sees different data and makes different decisions.

- Outputs (`Logger.recordOutput`) go under `RealOutputs/` on the robot and `ReplayOutputs/` in
  replay. `starforge replay-check` checks they match ([page 5](05-use-the-tools.md#sim-and-replay-checks)).
- Time is an input too. Control logic (edge timeouts, homing, LED patterns, rumble pulses) reads
  `ReplayedClock`, AdvantageKit's loop timestamp, which replay reproduces. `FpgaClock` reads the
  live FPGA timer and is used only for loop timing, which is never fed back into a decision
  (decision D20 on [page 12](12-decisions.md)).
- Anything else read from the Systemcore directly, such as the battery voltage, must be logged as an
  input first (`LoggedBatteryMonitor`), or replay sees the replay computer's values.

!!! warning "Only logged inputs"
    `HeadingSource` says it in its Javadoc: only logged inputs may feed a heading source. The same
    is true for every decision in a subsystem.

## 3. Real, Sim and None: IO strategies

Each mechanism has three IO implementations. The robot picks one at startup:

| IO | When | What it does |
| --- | --- | --- |
| `ElevatorIOTalonFX` | On the real robot | Talks to Talon FX motors with Phoenix 6 |
| `ElevatorIOSim` | In simulation | Runs physics and a copy of the Talon's control math |
| `ElevatorIONone` | In replay | Does nothing. The interface's default methods are empty, and AdvantageKit fills the inputs from the log |

The subsystem does not know which one it has. This is the **strategy pattern**: one interface,
swappable implementations, chosen by whoever builds the object (manual dependency injection).

```java
ElevatorIO io =
    switch (mode) {
      case REAL -> new ElevatorIOTalonFX(ElevatorConstants.CONFIG, phoenix);
      case SIM -> new ElevatorIOSim(ElevatorConstants.CONFIG, SimEnvironment.nominal());
      case REPLAY -> new ElevatorIONone();
    };
```

## 4. Units

Starforge uses SI units at the mechanism, everywhere (record Javadoc in `mechanism/config/MechanismGains.java`,
`ElevatorConfig.java`, `PivotConfig.java`; library paths are relative to
`starforge-lib/src/main/java/org/team11785/starforge/`):

| Mechanism | Position | Velocity | Gains |
| --- | --- | --- | --- |
| Elevator | meters of carriage travel | m/s | kP in V/m, kV in V/(m/s), kA in V/(m/s²) |
| Pivot | radians, 0 = horizontal, positive raises the arm | rad/s | kP in V/rad, kV in V/(rad/s) |
| Roller, flywheel | radians of the output shaft | rad/s | kP in V/(rad/s), kV in V/(rad/s) |

kS and kG are always plain volts.

A Talon FX does not think in meters or radians. It counts **mechanism rotations**: rotor rotations
divided by `SensorToMechanismRatio`. `MechanismUnits` converts:

- **Rotary** (`MechanismUnits.rotary(gearbox)`): one mechanism rotation is one output turn, 2π rad.
  The ratio is the gear reduction.
- **Linear** (`MechanismUnits.linear(gearbox, drumRadius)`): the ratio is chosen so one mechanism
  rotation is **one meter**. Then the Talon's "rotations" are meters.

Evidence: `mechanism/config/MechanismUnits.java:16-25`; gains are converted in
`hardware/phoenix/TalonFXConfigFactory.java:71-76`; test `MechanismUnitsTest`.

### Worked example: why Talon kP numbers look big

The pivot in the tests (`MantaLikeConfigs.pivot`) has a reduction of (80/10)·(82/20) = 32.8 and
kP = 40 V/rad.

- Error of 0.1 rad (about 5.7°) → 40 × 0.1 = **4 V**.
- The Talon wants volts per rotation. One rotation is 2π rad, so
  `TalonFXConfigFactory` writes kP = 40 × 2π ≈ **251 V/rot**.
- Same 5.7° error in rotations: 0.1 / 2π ≈ 0.0159 rot × 251 ≈ **4 V**. Same answer.

So a big Talon kP is often a normal per-radian kP times 2π. The elevator needs no factor: its
mechanism rotation is one meter, so kP = 60 V/m becomes 60 V/rot.

For the same elevator, reduction 3.822 and a 1-inch (0.0254 m) drum:

```
SensorToMechanismRatio = 3.822 / (2π × 0.0254) ≈ 23.95 rotor rotations per meter
```

## 5. Feedforward and feedback gains

The voltage a Talon (and the Starforge sim) applies in a profiled move is:

```
V = kP·(setpointPosition − position)          feedback: fix the error
  + kD·(setpointVelocity − velocity)
  + kS·sign(setpointVelocity)                 feedforward: what the physics needs
  + kG·gravityScale(position)
  + kV·setpointVelocity
  + kA·setpointAcceleration
```

| Gain | Meaning | Where it comes from |
| --- | --- | --- |
| kS | Volts to overcome friction | Measured (SysId, `starforge fit`) |
| kG | Volts to hold against gravity. Elevator: same everywhere (`ConstantGravity`). Arm: × cos(angle) (`CosineGravity`) | Model, then measured |
| kV | Volts per unit of speed (back-EMF) | Model, then measured |
| kA | Volts per unit of acceleration (inertia) | Model, then measured |
| kP | Volts per unit of position error | Tuned |
| kD | Volts per unit of velocity error | Tuned |

**Feedforward** does most of the work. **Feedback** (kP, kD) only fixes what feedforward got
wrong. Good feedforward means a small kP is enough.

`FeedforwardFromModel` predicts kG, kV and kA from the motor model, the gearbox and the mass. It
ignores friction, so you add kS (and kP, kD) yourself:

```java
MechanismGains gains =
    FeedforwardFromModel.elevator(gearbox, DRUM_RADIUS_METERS, MASS_KG, MAST_ANGLE_RADIANS)
        .withFeedback(KP, KD, KS);
```

### Worked example: elevator

The test elevator (`MantaLikeConfigs.elevator`): two Kraken X60 (FOC), reduction 3.822, drum radius 0.0254 m, 8.16 kg, mast at
82°. The model gives about:

| Gain | Value |
| --- | --- |
| kG | 0.337 V |
| kV | 2.96 V/(m/s) |
| kA | 0.035 V/(m/s²) |

These come from `FeedforwardFromModel.elevator` (`mechanism/model/FeedforwardFromModel.java:19`);
the test `FeedforwardFromModelTest.elevatorKgHoldsTheWeightAlongTheMast` checks kG is between 0.30
and 0.37 V. The numbers in the table were computed by hand from the same formula while writing this
page.

Moving up at a steady 1.5 m/s: V = 0.337 + 2.96 × 1.5 ≈ **4.8 V**. If the carriage is 2 cm behind
the profile and kP = 60 V/m, feedback adds 60 × 0.02 = **1.2 V**.

### Worked example: swerve steering

A steer motor with kP = 100 V/rot (the steer `Slot0Configs` in the Orion swerve robot's
`TunerConstants.java:33`, a separate repo; whether it is tuned for the real robot is not known). A 10° error is 10/360 ≈ 0.0278 rot, so
kP alone gives 100 × 0.0278 ≈ **2.8 V**. Per radian that kP is 100 / 2π ≈ 15.9 V/rad: 10° is
0.1745 rad, and 15.9 × 0.1745 ≈ 2.8 V. The robot and its sim use one set of steer gains (see
[Decisions](12-decisions.md)).

## 6. Motion profiles

A position move does not jump straight to the goal. The Talon follows a moving **setpoint** that
travels smoothly to the goal. `MotionConstraints.shape()` picks the shape:

| Shape | `ProfileShape` | Talon request | How it moves |
| --- | --- | --- | --- |
| Trapezoid | `TRAPEZOID` | `MotionMagicVoltage` | Speeds up at `acceleration`, cruises at `cruiseVelocity`, slows down. Optional `jerk` smooths the corners |
| Expo | `EXPONENTIAL` | `MotionMagicExpoVoltage` | The fastest move the kV/kA model allows with the voltage available. `cruiseVelocity` acts as a cap |

!!! note "What the sim leaves out"
    The simulated trapezoid ignores jerk, and the simulated Expo profile ignores the cruise-velocity
    cap. Both are written in the Javadoc of `MotionConstraints` and `ExponentialSetpoints`.

## 7. How the simulation works

`SimMotorDriver` is a pretend Talon FX. Each robot loop (20 ms) it runs **20 sub-steps of 1 ms**
(`SimStepping.talonRate()`, `mechanism/sim/SimStepping.java:9`), like the Talon's 1 kHz control
loop. Each sub-step (`mechanism/sim/SimMotorDriver.java:88-96`):

1. The active `SimControl` asks for a voltage (`NeutralControl` for brake, `CoastControl`,
   `VoltageControl`, `VelocityControl` or `ProfiledPositionControl`; `TorqueCurrentControl` turns
   an amps request into volts).
2. **Soft limits**: if the voltage pushes further past a limit, it becomes 0.
3. **Stator current clamp** (`StatorCurrentClamp`): the voltage is kept within
   `back-EMF ± currentLimit × resistance`, so current never exceeds the limit.
4. **Supply current clamp** (`SupplyCurrentClamp`): the voltage is lowered until the battery
   current is within the supply limit, which drops to the lower limit after its time.
5. **Battery clamp**: the voltage is kept within ± the battery voltage (12 V with
   `NominalBattery`).
6. The plant (`MotorPlant`: a DC motor and its load in plain Java) steps 1 ms.

Gravity is a load on the plant: `ElevatorGravityLoad` for a mast at any angle, `ArmGravityLoad`
for an arm with its real mass and center of mass. A pivot riding a carriage or another arm also
feels its parent's tilt and acceleration (`MountMotion`).

By default the plant is ideal: no friction, exactly the mass and motor in the config. To make a
step test honest, give the IO sim `SimPlantOptions` with Coulomb and viscous friction
(`SimFriction`) and a model mismatch (`PlantMismatch`, e.g. 20% heavier than the gains think).
Every option is deterministic, so tests stay repeatable.

Calling `use(control)` with the mode that is already active keeps its state, so retargeting a
moving profile does not restart it.

## 8. Step tests

A **step test** commands a sudden change (a step) and measures how the mechanism answers.

| Measure | Library name | Meaning |
| --- | --- | --- |
| Reach time | `reachSeconds` | First time the value came within tolerance |
| Settle time | `settleSeconds` | Time after which it stayed within tolerance |
| Overshoot | `overshoot` | Farthest it went past the target, in mechanism units |

`MechanismStepTest` holds `startValue` for `holdSeconds`, steps to `stepValue`, measures for
`measureSeconds`, and passes when settle time ≤ `maxSettleSeconds` and overshoot ≤
`maxOvershoot` (`tuning/StepResponse.java:14`). A mechanism that never settles has a NaN settle time
and fails (test `StepTestScoringTest.neverSettlingReportsFail`).

The `starforge track` tool grades steps found in logs, with slightly different measures: **rise
time** (10% to 90% of the step), settle time into a band (default 5% of the step), overshoot in
percent, and steady-state error.

```mermaid
flowchart LR
  A[hold start value] --> B[step]
  B --> C[measure each loop]
  C --> D{settled in time and overshoot small?}
  D -->|yes| E[PASS]
  D -->|no| F[FAIL]
```

## 9. When the robot enables

Mechanisms keep their boot position when the robot enables: an elevator or pivot holds where it
is, a roller or flywheel stops (`HoldOnEnable`). A goal given by an auto in the same loop wins,
because `autonomousStart` runs before the subsystem's `periodic`.

The goal (`GoalMeters`, `GoalRadians`) is NaN while a mechanism runs open loop or is stopped, so
`AtGoal` is false instead of comparing against an old goal.
