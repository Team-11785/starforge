# 21. Add a swerve drive

This page wires the library's swerve drive into a robot project, from a Phoenix Tuner X
`TunerConstants` file to driving in sim, tuning, SysId and PathPlanner. The code is taken from the
Orion swerve robot (`orion-swerve-akit`, branch `phase1`), which builds and passes its replay check
against this library. Library paths are relative to
`starforge-lib/src/main/java/org/team11785/starforge/`.

You need: the library in the robot's `build.gradle` ([page 1](01-getting-started.md)), the
AdvantageKit, Phoenix 6 and WPILib command vendordeps, and the ideas from
[page 2](02-concepts.md). maple-sim, PathPlannerLib and Studica are optional: add their vendordeps
only if you use the sim, PathPlanner or a NavX ([page 12](12-decisions.md), D13).

## What the library gives you

| Piece | Class | Where |
| --- | --- | --- |
| The subsystem commands talk to | `Drive` | `swerve/Drive.java` |
| Assembly from IO objects | `SwerveDriveFactory.create` | `swerve/SwerveDriveFactory.java:27` |
| Tuner X adapter | `TunerSwerve` | `swerve/tuner/TunerSwerve.java:47` |
| Real modules and gyros | `ModuleIOTalonFX`, `ModuleIOTalonFXS`, `GyroIOPigeon2`, `GyroIOPigeon3`, `GyroIOT265`, `GyroIONavX` | `swerve/io/...` |
| Physics sim | `MapleDrivetrainFactory`, `SimulatedField`, `ModuleIOSim`, `GyroIOSim` | `swerve/sim/` |
| Driver commands | `JoystickDrive`, `DriveAtAngle`, `StopWithX`, `ResetHeading` | `swerve/command/` |
| Tuning tests | T1 `SteerStepTest`, T3 `WheelRadiusTapeTest`, T4 `TenSpinTest` | `swerve/tuning/` |
| SysId | `DriveSysId`, `SteerSysId`, `FeedforwardCharacterization`, `WheelRadiusSpinCharacterization` | `swerve/characterization/` |
| PathPlanner | `PathPlannerSetup.configure` | `swerve/pathplanner/PathPlannerSetup.java:23` |

The robot keeps only what is about that robot: `TunerConstants`, which gyros it carries, the
motors, the mass and the field.

## Step 1: let AdvantageKit log the library

!!! warning "Call `StarforgeAutoLogOutputs.allow()` first"
    `Drive` logs `Odometry/Robot`, `SwerveStates/Measured` and `SwerveChassisSpeeds/Measured` with
    `@AutoLogOutput`. AdvantageKit only reads those annotations in the robot's own packages, so
    without this call the keys **silently stop logging**: no error, no warning, just an empty
    odometry pose in AdvantageScope. Call it in the `Robot` constructor, before `Logger.start()` and
    before the `RobotContainer` is built (`diagnostics/StarforgeAutoLogOutputs.java:15`).

```java
public Robot() {
  StarforgeAutoLogOutputs.allow();
  // ... data receivers, Logger.start(), then new RobotContainer()
}
```

Call `PhoenixSignals.refreshAll()` once per loop at the top of `robotPeriodic`, before the
scheduler, as for any Phoenix mechanism ([page 11](11-phoenix-and-sim-internals.md)).

## Step 2: read TunerConstants in one place

Generate `TunerConstants.java` with Phoenix Tuner X as usual. Then build one `TunerSwerve` from it;
nothing else in the robot reads the generated file, so regenerating it cannot leak further.

```java
final class TunerModules {
  static TunerSwerve swerve() {
    return new TunerSwerve(
        TunerConstants.kCANBus,
        TunerConstants.DrivetrainConstants,
        TunerConstants.kSpeedAt12Volts.in(MetersPerSecond),
        List.of(
            TunerConstants.FrontLeft,
            TunerConstants.FrontRight,
            TunerConstants.BackLeft,
            TunerConstants.BackRight));
  }
}
```

The module order must be front left, front right, back left, back right (`ModuleCorner`).
`TunerSwerve` assumes every module is built the same: the first module's gains, ratios and limits
stand for all of them.

| You need | `TunerSwerve` method | Line |
| --- | --- | --- |
| `DriveConfig` (positions, wheel radius, ratio, slip current, top speed) | `driveConfig()` | `TunerSwerve.java:72` |
| Talon FX + CANcoder module IOs | `talonFXModuleIO(index, phoenix)` | `TunerSwerve.java:83` |
| The Pigeon 2 or Pigeon 3 Tuner X set up, with its mount pose | `pigeon(mountPose, phoenix)` | `TunerSwerve.java:97` |
| The steer gains and Expo profile for the sim | `steerControlSpec()` | `TunerSwerve.java:115` |
| The module as maple-sim builds it | `moduleSimSpec(driveMotor, steerMotor)` | `TunerSwerve.java:127` |
| The drive motor model and the startup gain check | `driveMotorModel(...)`, `driveFeedforwardCheck(...)` | `TunerSwerve.java:148`, `:164` |

## Step 3: list the gyros

Heading comes from the first **connected** gyro in a priority list, and from the wheel encoders
when none is (`SwerveDriveFactory.java:27`, `HeadingChain`). An empty list drives on encoders
alone. Each gyro is a `NamedGyro(io, name)`, logged under `Drive/Gyro/<name>`.

```java
public static final List<GyroType> GYROS = List.of(GyroType.PIGEON_2, GyroType.T265);
```

```java
List<NamedGyro> gyros = List.of(
    new NamedGyro(swerve.pigeon(PIGEON_MOUNT_POSE, phoenix), "Pigeon"),
    new NamedGyro(new GyroIOT265(NetworkTableInstance.getDefault()), "T265"));
Drive drive = SwerveDriveFactory.create(moduleIOs, gyros, swerve.driveConfig(), odometryLock);
```

| Gyro | IO class | Needs |
| --- | --- | --- |
| Pigeon 2 or 3 | `GyroIOPigeon2`, `GyroIOPigeon3` (via `TunerSwerve.pigeon`) | Phoenix 6 |
| T265 over the t265-bridge | `GyroIOT265` | NetworkTables only |
| NavX | `GyroIONavX` | the Studica vendordep |
| maple-sim gyro | `GyroIOSim` | maple-sim |
| replay / not fitted | `GyroIONone` | nothing |

Switching gyros never makes the heading jump: `FallbackHeading` re-seeds the new source from the
last output. At boot it starts on whichever source is connected, with that source's own heading
(`heading/FallbackHeading.java:39`, `FallbackHeadingTest.startupWithPrimaryConnectedReportsThePrimaryRawHeading`).

Build the same graph for real, sim and replay, and change only the IO objects. The Orion robot does
it with one `RobotHardware` interface and `RealHardware`, `SimHardware` and `ReplayHardware`
implementations; replay uses `ModuleIONone` and `GyroIONone` and AdvantageKit fills their inputs
from the log.

## Step 4: drive it

The driver commands take a `DriveInput` (forward, left and counter-clockwise, each in [-1, 1]), so
any controller works. `XboxDriveInput` adapts an Xbox pad; write another small class for a
joystick or a custom panel.

```java
private final CommandXboxController controller = new CommandXboxController(0);
private final DriveInput driverSticks = new XboxDriveInput(controller);

drive.setDefaultCommand(new JoystickDrive(drive, driverSticks));
controller.a().whileTrue(new DriveAtAngle(drive, driverSticks, Rotation2d.ZERO));
controller.x().onTrue(new StopWithX(drive));
controller.b().onTrue(new ResetHeading(drive));
```

`JoystickDrive` applies a round deadband, squares the stick, slew-limits it as one arrow
(`input/TranslationSlew.java`), scales it to the real top speed and drives field-relative from the
driver's side (`swerve/command/JoystickDrive.java`, `input/ShapedDriveInput.java`).

### Ask the wheels only for what they can do

By default the drive runs every requested velocity at once (`ImmediateSetpoints`). Pass a
`GripLimitedSetpoints` to change velocity only as fast as the tread grips and the motors push:

```java
WheelLimits limits = WheelLimits.forTread(
    CHASSIS_PHYSICS.wheelCoefficientOfFriction(), SHARE_OF_GRIP,
    config.maxLinearSpeedMetersPerSec(), driveMotorModel.timeConstantSeconds());
Drive drive = SwerveDriveFactory.create(
    moduleIOs, gyros, config, odometryLock,
    new GripLimitedSetpoints(config.moduleTranslations(), limits));
```

- **Grip.** Driving and turning share one friction budget. When the request needs more, every part is
  scaled together, so the robot still heads straight for the requested motion.
- **Motor.** A motor pushes less the faster it turns: `(top speed − speed) / τ`, with τ = kA / kV.
  Keeping the setpoint inside that stops it running ahead, so braking starts when it is asked for.
- **Feedforward.** The planner knows the acceleration it chose, and each module sends its part to the
  drive motor for **kA**. With kA = 0 that does nothing. `DriveFeedforwardCheck` logs the kA to expect.

- **Stopping.** `drive.stop()` brakes over many loops, so the drive keeps at it after the command that
  asked has ended. `stopWithX()` crosses the wheels once the robot stands still.
- **Pinned.** The setpoint stays within 1.5 m/s of what the wheels do (`SetpointTracker`), so a robot held by
  a defender backs up at once when the stick is reversed.

It covers every command, autos included, because it sits inside `Drive.runVelocity`. In the template's
sim, on 7 s of full-stick reversals, the measured speed followed the setpoint to 0.26 m/s RMS instead of
0.61 m/s. Wheel slip hardly changed there, because the sim's drive loop is too soft to spin the wheels;
whether it helps on carpet needs a robot ([page 16](16-open-questions.md#simulation)).

### Keep the battery up: the supply current limit

A **stator** limit caps how hard a motor pushes. A **supply** limit caps what it takes from the battery, and
that is what makes the voltage sag. Set it on the drive motors in `TunerConstants`:

```java
new CurrentLimitsConfigs()
    .withSupplyCurrentLimit(Amps.of(40))
    .withSupplyCurrentLimitEnable(true)
```

`TunerSwerve` hands the same number to the sim. In the template's sim, 7 s of full-stick reversals:

| Limit per motor | Lowest voltage, worn battery | Lowest voltage, fresh battery | Distance, fresh battery |
| --- | --- | --- | --- |
| none | 6.75 V (the brownout floor) | 7.98 V | 19.2 m |
| 70 A (Phoenix's default) | 6.75 V | not run | not run |
| 50 A | 6.75 V | not run | not run |
| 40 A (the template) | 7.32 V | 9.58 V | 18.7 m |
| 30 A | 8.17 V | not run | not run |

These runs only drove. Leave room for the mechanisms; with `DrivetrainBattery` as their battery they pull the
same voltage down. Switch batteries with
`SimConstants.BATTERY` (`SimBattery.FRESH` or `WORN`). Why the limit is in the motor and not in the
setpoints: D31 on [page 12](12-decisions.md).

## Step 5: simulate it with maple-sim

The sim puts the robot body on a maple-sim field with wheel grip, slip and wall collisions. The
steer loop runs the real Slot0 gains and Motion Magic Expo profile on every 1 kHz physics sub-tick
(`swerve/sim/SubTickSteerController.java`), so steer tuning done in sim carries over.

```java
SwerveModuleSimSpec moduleSpec = swerve.moduleSimSpec(KRAKEN_X60, KRAKEN_X60);
SteerControlSpec steer = swerve.steerControlSpec();
SwerveDriveSimulation drivetrain = MapleDrivetrainFactory.create(
    new MapleDrivetrainSpec(swerve.driveConfig(), moduleSpec, steer, CHASSIS_PHYSICS,
        STEER_KA_VOLTS_PER_ROT_PER_SEC_SQ, COTS.ofPigeon2()),
    SIM_START_POSE);
SimulatedField field = new SimulatedField(new Arena2026Rebuilt(), drivetrain);

ModuleIO module = new ModuleIOSim(drivetrain.getModules()[i], moduleSpec, SIM_DRIVE_GAINS, steer);
GyroIO gyro = new GyroIOSim(drivetrain.getGyroSimulation());
```

Call `field.step()` from `simulationPeriodic`, after the scheduler. `ChassisPhysics` is the body:
mass, bumper size, tread grip and the steer inertia; a measured steer kA replaces that inertia
through `SteerMotorModel` (`MapleDrivetrainFactory.java:23`). The season is only the arena you
pass in. For game pieces moving through the robot (intake, holder, launcher), see
`simulation.gamepiece` on [page 10](10-where-is-x.md#game-pieces-in-sim).

!!! note "Applied volts in sim and on the robot"
    The sim logs `TurnAppliedVolts` and `DriveAppliedVolts` as the time-weighted average over the
    loop's physics sub-ticks (`LoopVoltageAverage`), so `starforge twin` can check a steer model
    from them. The real Talon logs Phoenix `MotorVoltage`, one sample from the latest status frame,
    which is not an average (`swerve/io/ModuleIOInputs.java`).

### The day-1 field

On kickoff day maple-sim has no arena for the new game, but the robot still has to drive in sim.
`simulation.arena` builds a field from walls alone: the four outer walls come from the new
AprilTag JSON's field length and width, and the game's big elements are added as straight walls
once the drawings are out. The robot drives, hits the walls and sees the AprilTags; there are no
game pieces until maple-sim models them.

```java
List<WallSegment> gameWalls = List.of(new WallSegment(4.0, 3.5, 4.0, 4.5));
ArenaFactory arena = new PerimeterArenaFactory(gameWalls);
SimulatedField field = new SimulatedField(arena.create(fieldLayout), drivetrain);
```

| Class | What it does |
| --- | --- |
| `WallSegment` | one straight wall between two points measured from the field center |
| `FieldPerimeter` | the walls: `outerWalls(layout)` or `rectangle(length, width)`, then `withWall`/`withWalls` |
| `PerimeterFieldMap` | a maple-sim `FieldMap` with one border line per wall |
| `NewSeasonArena` | a `SimulatedArena` on that map whose `placeGamePiecesOnField` places nothing |
| `PerimeterArenaFactory` | an `ArenaFactory`: outer walls from the layout plus the game walls |

When maple-sim ships the season's arena, the robot swaps in an `ArenaFactory` that returns it
(the template's `sim/Rebuilt2026ArenaFactory` shows one) and nothing else changes. Like the rest of
the sim code these classes need the maple-sim vendordep (D13); `FieldPerimeter` and `WallSegment`
are plain Java and tested in `FieldPerimeterTest`. The template wires it in `sim/SimConstants`
(`GAME_WALLS`, `ARENA`).

## Step 6: check the drive feedforward at startup

`TunerSwerve.driveFeedforwardCheck` compares the drive Slot0 gains with the motor model and the
robot's mass, logs both under `Drive/Model/`, prints them, and raises a warning alert when drive kS
is 0 while the sim models drive friction (Tuner X's default `DriveFrictionVoltage` is 0.2 V).

```java
swerve.driveFeedforwardCheck(
        swerve.driveMotorModel(DCMotor.getKrakenX60(1), ROBOT_MASS_KG, WHEEL_INERTIA_KG_M2))
    .report();
```

The expected kA includes each wheel's share of the robot mass at the tread, `m/N · r²`, not only
the wheel's inertia; with the wheel alone the twin check found kA about 2.4× too small
(`DriveMotorModelTest.wheelOnlyKaIsAboutTheShortfallTheTwinFound`). Gains are per wheel rotation,
the units of the library's drive Slot0 (`SensorToMechanismRatio` is the drive ratio).

## Step 7: run the tuning tests

List the tests as autonomous OpModes and run them from the Driver Station. Each grades or reports its
result in the log.

```java
OpModeCommands autos = new OpModeCommands(
    new DriverStationOpModes(RobotMode.AUTONOMOUS), "Example", new ExampleAuto(drive));
autos.add("Tuning T1: Steer Step Test", "Tuning", new SteerStepTest(drive));
autos.add("Tuning T3: Wheel Radius Tape Test", "Tuning", new WheelRadiusTapeTest(drive));
autos.add("Tuning T4: Ten Spin Test", "Tuning", new TenSpinTest(drive));
```

| Test | What it does | Read the result |
| --- | --- | --- |
| T1 steer step | Points every module to 0°, then steps to 90°; pass is settle ≤ 0.120 s and overshoot ≤ 2°. The robot does not move | `Tuning/SteerStep/...` per module |
| T3 wheel radius by tape | Drives straight slowly for a target distance; you tape the real distance and type it into `Tuning/WheelRadiusTape/MeasuredDistanceMeters` | `Tuning/WheelRadiusTape/CorrectedWheelRadiusMeters` |
| T4 ten spins | Spins until the heading source counts 3600°; you type the eye offset into `Tuning/TenSpin/EyeOffsetDegrees` | `Tuning/TenSpin/CorrectionFactor` |

T4 checks the wheel radius and module geometry with encoder heading, and the gyro's yaw scale with
a gyro.

## Step 8: SysId

`DriveSysId` and `SteerSysId` give quasistatic and dynamic commands in each direction;
`FeedforwardCharacterization` runs a slow ramp and fits drive kS and kV; `WheelRadiusSpinCharacterization`
measures the wheel radius by spinning with the gyro.

```java
DriveSysId driveSysId = new DriveSysId(drive);
autos.add("Drive SysId (Quasistatic Forward)", "SysId",
    driveSysId.quasistatic(SysIdRoutine.Direction.FORWARD));
SteerSysId steerSysId = new SteerSysId(drive);
autos.add("Steer SysId (Dynamic Forward)", "SysId",
    steerSysId.dynamic(SysIdRoutine.Direction.FORWARD));
```

The routine state is logged under `Drive/SysIdState` and `Drive/SteerSysIdState`; the steer test
also logs `Drive/SteerSysId/Module<N>/...` position, velocity and volts. Fit the log with
`starforge fit` ([page 5](05-use-the-tools.md)), put the gains into `TunerConstants`, and give the
steer kA to the sim so its steer inertia matches.

## Step 9: PathPlanner

`PathPlannerSetup.configure(drive, driveConfig, settings)` wires `AutoBuilder` to the drive and
installs the replayable AD* pathfinder (`LocalADStarAK`). Call it before building the autos.

```java
PathPlannerSetup.configure(drive, driveContainer.getConfig(), new PathPlannerSettings(
    ROBOT_MASS_KG, MOMENT_OF_INERTIA_KG_M2, WHEEL_COF, DCMotor.getKrakenX60Foc(1),
    TRANSLATION_KP, ROTATION_KP));
autoChooser = new LoggedDashboardChooser<>("Auto Choices", AutoBuilder.buildAutoChooser());
```

The active path and target pose are logged as `Odometry/Trajectory` and
`Odometry/TrajectorySetpoint`.

## Check it

1. Run the sim and drive: `Odometry/Robot` moves in AdvantageScope. If it is empty, Step 1 is
   missing.
2. Run the robot's replay check (`tools/replay/check_replay.sh`, a wrapper around `starforge
   replay-check`): it must print `PASS: replay matches the original`.
3. Run T1 in sim, then on the robot, and compare with `starforge twin LOG --swerve`
   ([page 5](05-use-the-tools.md)).

Every key the drive logs is in [appendix B](18-appendix-logged-keys.md#swerve-drive), and every
config record in [appendix A](17-appendix-config-records.md#swerve-records).
