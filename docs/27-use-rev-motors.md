# 27. Use REV motors

This page wires REV hardware into a robot: an elevator, a wrist, a roller and a flywheel on SPARK
MAX or SPARK Flex, and a MAXSwerve drive. Starforge's REV support uses the same config records as
the Talon FX path, so a mechanism moves between vendors by changing one IO line. The examples
compile in a scratch robot that builds against this branch with REVLib in its vendordeps. Library
paths are relative to `starforge-lib/src/main/java/org/team11785/starforge/`.

You need: the REVLib vendordep (**2026.0.5**, REV's `REVLib-2026.json`, the release for WPILib
2026.2.1) in the robot's `vendordeps/`, besides the ones Starforge already requires
([page 1](01-getting-started.md)). REVLib is `compileOnly` in the library and is not in the
Starforge vendordep's `requires` ([page 12](12-decisions.md), D13 and D22). A robot without REVLib
builds fine and only fails if it constructs a Spark IO.

!!! warning "Nothing here has run on a real Spark yet"
    The config mapping, unit conversions, retries and control strategies are unit tested; the
    REVLib calls themselves are not. See [page 16](16-open-questions.md#rev-hardware) for what needs
    a robot.

## What is supported

| Hardware | Class | Notes |
| --- | --- | --- |
| SPARK MAX or SPARK Flex, leader + one follower | `hardware/rev/SparkMotorGroup.java` | The follower comes from `CanMotorIds`, like the Talon path |
| NEO, NEO Vortex, NEO 550 | `hardware/rev/SparkMotorType.java` | `dcMotor()` gives the `DCMotor` for `Gearbox` and the sim |
| Elevator | `mechanism/elevator/io/ElevatorIOSpark.java` | MAXMotion, one gain slot per stage (up to 3 of the Spark's 4) |
| Pivot / arm / wrist | `mechanism/pivot/io/PivotIOSpark.java` | Motor encoder seeded at boot, or a through-bore on the data port (`PivotEncoder.sparkAbsolute`) |
| Roller / intake | `mechanism/roller/io/RollerIOSpark.java` | Voltage or on-Spark velocity, optional piece sensor |
| Flywheel | `mechanism/flywheel/io/FlywheelIOSpark.java` | On-Spark velocity control |
| Swerve module | `swerve/io/rev/ModuleIOSpark.java` | Spark drive and steer; through-bore on the steer Spark (MAXSwerve) or a CANcoder |
| Swerve adapter | `swerve/io/rev/SparkSwerve.java` | The REV counterpart of `TunerSwerve` |
| Data-port limit switches | `LimitSwitchSource.sparkDataPort`, `HardwareLimits.reverseHomeOnSpark` | Stop in the Spark's loop, optional auto-set of the position |

Sim and replay do not change: `ElevatorIOSim`, `PivotIOSim`, `RollerIOSim`, `FlywheelIOSim`,
`ModuleIOSim` and the `*IONone` classes are vendor-independent and take the same config records.
REV's `SparkSim` is not used: it needs the HAL, so it cannot run in plain JUnit, and the library's
own sim already models the same physics.

## Units: read this before tuning

The Spark counts in whatever its **conversion factors** say. Starforge sets them so the Spark
itself counts **mechanism units**: meters for an elevator, radians for anything rotary, wheel
radians for a swerve drive, module radians for a swerve steer
(`hardware/rev/SparkUnits.java:29`, `positionFactor()`). So setpoints, soft limits, MAXMotion
limits, limit-switch positions and kS/kV/kA/kG go to the Spark exactly as they are in
`MechanismGains` and `MotionConstraints`. Unlike a Talon, there is no 2π step for rotary gains.

Three things still differ, and `SparkUnits` handles each one:

| Quantity | Spark native unit | Starforge converts |
| --- | --- | --- |
| Velocity | motor RPM | velocity factor = position factor / 60 (`SparkUnits.java:34`) |
| kP | duty cycle per unit of error | kP / nominal volts (`SparkUnits.java:39`) |
| kD | duty cycle × ms per unit | kD × 1000 / nominal volts (`SparkUnits.java:44`) |
| kS, kV, kA, kG, kCos | volts (per unit/s, per unit/s²) | unchanged |
| kCos ratio | feedback units to rotations | 1 / 2π for radians (`SparkUnits.cosineRatioForRadians`) |

The PID output is a duty cycle, so it only equals volts at a fixed voltage. Starforge always turns
on **voltage compensation** at `SparkSettings.nominalVolts` (12 V by default), which makes a duty
cycle of 1 exactly 12 V and the kP conversion exact. Tests: `SparkUnitsTest`.

!!! danger "Swerve drive gains are per wheel radian"
    The drive Spark's factor is `2π / driveGearRatio`, so it counts **wheel radians** and its gains
    are per wheel radian (`swerve/io/rev/SparkDriveGains.java`). Gains measured per motor rotation
    (SysId on the motor, or copied from a Tuner X file) must go through
    `SparkDriveGains.perMotorRotation(..., driveGearRatio)`; gains per wheel rotation through
    `perWheelRotation`. A per-motor kV passed as per-wheel is off by the gear ratio, the bug that bit
    the CTRE drive twice. `SparkSwerve.driveFeedforwardCheck` catches it at startup
    (`SparkSwerveConfigFactoryTest.feedforwardCheckAcceptsModelGainsAndFlagsPerMotorRotationGains`).

## Step 1: robot-wide settings

```java
SparkSettings settings = SparkSettings.defaults();
```

`SparkSettings(nominalVolts, signals, loopPeriodSeconds)` (`hardware/rev/SparkSettings.java`):
12 V compensation, REVLib's default status frame periods and a 20 ms loop. There is nothing to
refresh each loop: Spark getters return the last frame received, so there is no Spark equivalent
of `PhoenixSignals.refreshAll()`. Each IO reads its Sparks once at the top of `updateInputs`
(`SparkMotorGroup.sample()`, `hardware/rev/SparkMotorGroup.java:62`).

## Step 2: an elevator on SPARK Flex

Two NEO Vortex on SPARK Flex, the follower opposed, and a normally-closed bottom switch on the
leader's data port that stops the motor and zeroes the elevator every time it closes.

```java
public static final SparkHardware HARDWARE = SparkHardware.sparkFlexVortex();

public static final ElevatorConfig CONFIG =
    new ElevatorConfig(
            "Elevator",
            new MotorGroupConfig(
                new CanMotorIds(BUS, LEADER_ID, FOLLOWER_ID, FOLLOWER_OPPOSES_LEADER),
                new Gearbox(SparkMotorType.NEO_VORTEX.dcMotor(), MOTOR_COUNT, REDUCTION),
                false,
                true,
                new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS)),
            DRUM_RADIUS_METERS,
            MASS_KG,
            MAST_ANGLE_RADIANS,
            new SoftLimits(0.0, MAX_HEIGHT_METERS),
            TOLERANCE_METERS,
            new MechanismGains(KP, KD, KS, KG, KV, KA),
            new MotionConstraints(
                CRUISE_METERS_PER_SEC, ACCEL_METERS_PER_SEC_SQ, NO_JERK, ProfileShape.TRAPEZOID))
        .withHardwareLimits(HardwareLimits.reverseHomeOnSpark(NORMALLY_CLOSED, 0.0));
```

```java
ElevatorIO io = new ElevatorIOSpark(ElevatorConstants.CONFIG, ElevatorConstants.HARDWARE, settings);
```

What the IO does (`mechanism/elevator/io/ElevatorIOSpark.java:40`):

- `SparkConfigFactory.base` writes inversion, brake, the **stator** limit as the smart current
  limit, voltage compensation, the encoder factors, a short velocity filter and the frame periods
  (`hardware/rev/SparkConfigFactory.java:40`).
- `slots` writes one slot per stage with kG as the Spark's constant gravity term
  (`SparkConfigFactory.java:62`); `maxMotion`, `softLimits` and `hardwareLimits` follow.
- The configuration is applied with `ResetMode.kResetSafeParameters` and
  `PersistMode.kPersistParameters`, retried 5 times; if every try fails an error alert names the
  Spark (`hardware/rev/SparkRetry.java:34`, `SparkConfigurationAttempt.java:25`).
- `runToHeight` sends one MAXMotion request; `updateInputs` re-sends it only when the carriage
  enters a new stage (`ElevatorIOSpark.java:78`, `MaxMotionPositionControlTest`).

## Step 3: a wrist with a through-bore

A NEO on a SPARK MAX with a REV through-bore on the SPARK MAX's data port, on the arm shaft. The
encoder must read 0 with the arm horizontal; the offset is **added** to the raw reading, like a
CANcoder's, and Starforge turns it into REV's zero offset (`SparkUnits.zeroOffsetFromAddedOffset`).

```java
new PivotConfig(
    "Wrist",
    new MotorGroupConfig(
        CanMotorIds.single("can_s0", MOTOR_ID),
        new Gearbox(SparkMotorType.NEO.dcMotor(), 1, REDUCTION),
        false,
        true,
        new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS)),
    MOI_KG_M2,
    MASS_KG,
    COM_METERS,
    new SoftLimits(MIN_RADIANS, MAX_RADIANS),
    START_RADIANS,
    TOLERANCE_RADIANS,
    new MechanismGains(20.0, 0.4, 0.1, 0.3, 0.9, 0.02),
    new MotionConstraints(8.0, 30.0, 0.0, ProfileShape.TRAPEZOID),
    PivotEncoder.sparkAbsolute(ENCODER_OFFSET_ROTATIONS, ENCODER_INVERTED),
    HardwareLimits.NONE);
```

```java
PivotIO io = new PivotIOSpark(WristConstants.CONFIG, SparkHardware.sparkMaxNeo(), settings);
```

The Spark closes its loop on the through-bore, reading radians in (-π, π] (zero-centered, so an arm
below horizontal reads negative). kG goes to the Spark's **kCos** with ratio 1/2π. REVLib 2026
drops a kG written after a kCos in the same slot, even a zero one, so Starforge writes only the one
it uses (`hardware/rev/SparkGravityType.java:20`). With `PivotEncoder.rotor()` the motor encoder is
seeded with the starting angle instead. A CANcoder cannot be a Spark's feedback; `PivotIOSpark`
refuses one (`PivotSparkFeedbackTest.aCancoderIsRefused`).

## Step 4: a roller and a flywheel

```java
RollerIO intake = new RollerIOSpark(INTAKE, SparkHardware.sparkMaxNeo550(), settings);
FlywheelIO shooter = new FlywheelIOSpark(SHOOTER, SparkHardware.sparkFlexVortex(), settings);
```

Velocity runs on the Spark (`kVelocity`) with its own kS and kV in volts per rad/s of the output.
A `PieceSensorIO` can be passed as the fourth argument of `RollerIOSpark`, as for the Talon IO.

## Step 5: swerve with MAXSwerve

`SparkSwerve` (`swerve/io/rev/SparkSwerve.java`) plays the role `TunerSwerve` plays for a Tuner X
file. The constants name the motors, so the motor model needs only the robot's mass.

```java
private static final SparkSwerveConstants DRIVETRAIN =
    new SparkSwerveConstants(
        SparkHardware.sparkMaxNeo(),
        SparkHardware.sparkMaxNeo550(),
        DRIVE_RATIO,
        STEER_RATIO,
        WHEEL_RADIUS_METERS,
        50.0,
        20.0,
        SparkDriveGains.perWheelRotation(0.0, 0.15, 0.59, 0.17),
        new SparkSteerGains(6.0, 0.0),
        true,
        SteerEncoderType.SPARK_DATA_PORT,
        true,
        "can_s0",
        4.46,
        0.15,
        0.1);

private static final List<SparkModuleConstants> MODULES =
    List.of(
        SparkModuleConstants.dataPort(
            1, 2, false, -0.25, new Translation2d(HALF_TRACK_METERS, HALF_TRACK_METERS)),
        SparkModuleConstants.dataPort(
            3, 4, false, 0.0, new Translation2d(HALF_TRACK_METERS, -HALF_TRACK_METERS)),
        SparkModuleConstants.dataPort(
            5, 6, false, 0.5, new Translation2d(-HALF_TRACK_METERS, HALF_TRACK_METERS)),
        SparkModuleConstants.dataPort(
            7, 8, false, 0.25, new Translation2d(-HALF_TRACK_METERS, -HALF_TRACK_METERS)));
```

```java
ReentrantLock odometryLock = new ReentrantLock();
PhoenixOdometryThread odometryThread =
    new PhoenixOdometryThread(NOT_CAN_FD, ODOMETRY_HZ, odometryLock);
SparkSwerve swerve = new SparkSwerve(DRIVETRAIN, MODULES);
ModuleIO[] modules = swerve.moduleIOs(SparkSettings.defaults(), odometryThread, signals);
drive = SwerveDriveFactory.create(modules, gyros, swerve.driveConfig(), odometryLock);
odometryThread.start();
swerve.driveFeedforwardCheck(swerve.driveMotorModel(ROBOT_MASS_KG, WHEEL_INERTIA_KG_M2)).report();
```

- **Absolute encoder.** `SteerEncoderType.SPARK_DATA_PORT` (MAXSwerve): the steer Spark closes its
  loop on the through-bore directly (`DataPortSteerEncoder`). `CANCODER` (SDS and others): the
  steer Spark runs on its motor encoder in module radians, seeded once from the CANcoder at boot
  (`CANcoderSteerEncoder`); the CANcoder's signal joins `PhoenixSignals`, so keep calling
  `refreshAll()`.
- **Steering** is the Spark's position PID with wrapping on (-π, π], so it always turns the short
  way. There is no profile: kV and kA do not exist for the Spark steer.
- **The odometry thread** is the shared `PhoenixOdometryThread`; Spark positions ride its generic
  (non-Phoenix) signals (`ModuleIOSpark.java:75`). A failed read repeats the last good position
  (`hardware/rev/HeldSparkSample.java:19`, `HeldSparkSampleTest`): positions are cumulative, so the
  missed motion shows up in the next sample. Encoder frames are set to the odometry period
  (`SparkSignalPeriods.atOdometryRate`).
- **The feedforward check** converts the per-wheel-radian gains to per wheel rotation and reuses
  `DriveFeedforwardCheck` (`SparkSwerve.java:82`).
- A gyro is still needed: a Pigeon 2 (`GyroIOPigeon2`) or NavX, as on [page 21](21-add-a-swerve-drive.md).
- Sim: `swerve.moduleSimSpec()` and `swerve.steerControlSpec()` feed `ModuleIOSim` and maple-sim.
  The sim still shapes each steer move with the library's Expo profile; the real Spark steps with PID
  only, so real steering is snappier than the sim's.

## CTRE and REV side by side

| | Talon FX (Phoenix 6) | SPARK MAX / Flex (REVLib 2026) |
| --- | --- | --- |
| Control loop | 1 kHz on the Talon | 1 kHz on the Spark (REV's closed-loop docs) |
| Units on the device | mechanism rotations; rotary gains ×2π | mechanism units (m, rad) through conversion factors |
| PID output | volts (or amps with FOC) | duty cycle, so kP/12 and kD×1000/12 with 12 V compensation |
| Feedforward | slot kS/kV/kA/kG, gravity type | 2026 `FeedForwardConfig` kS/kV/kA and kG **or** kCos |
| Profile | Motion Magic trapezoid and Expo | MAXMotion trapezoid only; Expo runs on the Systemcore (below) |
| Jerk | Motion Magic jerk | none |
| Gain slots | 3 | 4 |
| Current limits | stator, supply, supply lower limit | smart current limit (stator-like) only; supply limits ignored |
| Supply current reading | measured | estimated: motor current × duty cycle |
| Torque-current FOC (Pro) | `ControlOutput.TORQUE_CURRENT_FOC` | not available; `ControlOutput` is ignored |
| Fused CANcoder (Pro) | yes | no; data-port through-bore, or a CANcoder that seeds at boot |
| Signal refresh | `PhoenixSignals.refreshAll()` once per loop | none; getters read the last frame |
| Signal rates | per signal, Hz | per status frame, ms (`SparkSignalPeriods`) |
| Odometry timestamps | device timestamps, latency-compensated; CAN FD `waitForAll` | **none**: stamped with Systemcore time at read |
| Hard limits | Talon pin, CANdi, CANcoder, CANrange; auto-set | data port only; stop and set-position behaviour |
| Ignoring soft limits for homing | per request | soft limits turned off by a config write, on again at the next request (`SoftLimitBypass`) |
| Live gain changes | `TalonFXLiveConfig`, no allocation | `SparkLiveConfig`, builds a small config per change |

### Exponential profiles

MAXMotion is trapezoidal only in REVLib 2026 (its S-curve mode is a `TODO` in the source). A
mechanism with `ProfileShape.EXPONENTIAL` therefore runs on the Systemcore:
`RioProfiledSparkPositionControl` advances the library's `ExponentialSetpoints` once per loop and
sends the profile position as a plain position setpoint, with the library's model feedforward
(`MechanismFeedforward` or `StagedElevatorFeedforward`) at the profile's velocity and acceleration
as the arbitrary feedforward (`hardware/rev/RioProfiledSparkPositionControl.java:60`). The Spark's
own kS/kV/kA/kG are then written as zero so they do not count twice (`SparkFeedforwardPlacement`).
The Spark's PID still runs at 1 kHz, but the setpoint moves in 20 ms steps, so expect softer
tracking than MAXMotion. Tests: `RioProfiledSparkPositionControlTest`.

### Timestamps

REVLib 2026.0.5 gives Spark status frames **no timestamp**: `SparkLowLevel.PeriodicStatus0` to `9`
carry values only, and nothing in the Spark API reports when a frame arrived. The only timestamped
REV frames are the detached encoder's (`DetachedEncoder.PeriodicStatus3/4`, the MAXSpline
encoder), which Starforge does not use. So Spark odometry samples are stamped with the FPGA clock
when the odometry thread reads them, and the real measurement can be up to one encoder frame period
older (10 ms at 100 Hz) plus CAN latency. A Talon's sample is corrected by the signals' latency; a
Spark's is not.

### CAN load

The Systemcore bus is CAN 2.0 at 1 Mbit/s, about 8000 frames per second at 100 % *(inferred: a
standard frame with 8 data bytes is about 125 bits with stuffing)*. A Spark sends only the frames
whose getters are called (REVLib 2026 enables a status frame on its first read), so the cost is:

| Frame | Holds | Default period | Starforge reads it |
| --- | --- | --- | --- |
| Status 0 | applied output, bus voltage, current, temperature, limit switches | 10 ms | every Spark |
| Status 1 | faults, warnings | 250 ms | not read |
| Status 2 | motor encoder position, velocity | 20 ms | mechanism leaders, swerve drives, CANcoder steers |
| Status 5 | absolute encoder position, velocity | 20 ms | data-port pivots, MAXSwerve steers |

At REVLib's periods a mechanism leader costs about 150 frames/s (about 2 % of the bus), a follower
about 100. A MAXSwerve module at 100 Hz odometry costs about 200 (drive) + 300 (steer), so four
modules use about 25 % of the bus before any mechanism *(inferred from the periods, not measured)*.
Raise `outputPeriodMs` for mechanisms that do not need 100 Hz current readings, but keep it short on
a leader with a follower: the follower copies the leader's applied output from status 0.

## Live tuning and homing

`useGains` and `useMotion` build a small config and send it with `configureAsync`, without
resetting or persisting (`hardware/rev/SparkLiveConfig.java`). Call them only when a value
changed, as the tunable-number plumbing already does.

`runHomingVoltage` turns the soft limits off with one config write and the next ordinary request
turns them back on (`SoftLimitBypassTest`). A Talon can ignore them per request; a Spark cannot.

## Check it

1. `JAVA_HOME=~/wpilib/2027/jdk ./gradlew build` in the robot, with `REVLib.json` in `vendordeps/`.
2. On the robot, watch the alerts at boot: a configuration that failed five times raises
   `<role> SPARK MAX <id>: applying the configuration failed after 5 tries (<error>)`.
3. Run a step test ([page 4](04-tune-a-mechanism.md)) and compare it with the sim, which uses the
   same gains in the same units.
