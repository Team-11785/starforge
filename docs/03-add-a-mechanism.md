# 3. Add a mechanism

This page wires an elevator and a wrist that rides on its carriage into a robot project. The code
below was compiled against Starforge 0.1.0-SNAPSHOT while this page was written. Library paths
are relative to `starforge-lib/src/main/java/org/team11785/starforge/`.

You need: the library in the robot's `build.gradle` ([page 1](01-getting-started.md)) and the
ideas from [page 2](02-concepts.md).

## Step 1: describe the elevator in a constants class

Everything about one mechanism goes into one config record. Start the gains from the motor model
(`FeedforwardFromModel`, `mechanism/model/FeedforwardFromModel.java:19`) and add kP, kD and kS.

```java
public final class ElevatorConstants {
  private static final String BUS = "can_s0";
  private static final int LEADER_ID = 17;
  private static final int FOLLOWER_ID = 9;
  private static final boolean FOLLOWER_OPPOSES_LEADER = true;
  private static final int MOTOR_COUNT = 2;
  private static final double REDUCTION = 3.822;
  private static final double DRUM_RADIUS_METERS = Units.inchesToMeters(1.0);
  private static final double MASS_KG = 8.16;
  public static final double MAST_ANGLE_RADIANS = Units.degreesToRadians(82.0);
  private static final double MAX_HEIGHT_METERS = 1.83;
  private static final double TOLERANCE_METERS = 0.01;
  private static final double STATOR_AMPS = 80.0;
  private static final double SUPPLY_AMPS = 60.0;
  private static final double KP = 60.0;
  private static final double KD = 1.0;
  private static final double KS = 0.0;
  private static final double CRUISE_METERS_PER_SECOND = 2.0;
  private static final double ACCELERATION_METERS_PER_SECOND_SQUARED = 4.0;
  private static final double NO_JERK = 0.0;
  private static final int INTERMEDIATE_STAGES = 2;
  private static final double CARRIAGE_OFFSET_METERS = 0.05;

  private static final Gearbox GEARBOX =
      new Gearbox(DCMotor.getKrakenX60Foc(1), MOTOR_COUNT, REDUCTION);

  public static final ElevatorConfig CONFIG =
      new ElevatorConfig(
          "Elevator",
          new MotorGroupConfig(
              new CanMotorIds(BUS, LEADER_ID, FOLLOWER_ID, FOLLOWER_OPPOSES_LEADER),
              GEARBOX,
              false,
              true,
              new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS)),
          DRUM_RADIUS_METERS,
          MASS_KG,
          MAST_ANGLE_RADIANS,
          new SoftLimits(0.0, MAX_HEIGHT_METERS),
          TOLERANCE_METERS,
          FeedforwardFromModel.elevator(GEARBOX, DRUM_RADIUS_METERS, MASS_KG, MAST_ANGLE_RADIANS)
              .withFeedback(KP, KD, KS),
          new MotionConstraints(
              CRUISE_METERS_PER_SECOND,
              ACCELERATION_METERS_PER_SECOND_SQUARED,
              NO_JERK,
              ProfileShape.TRAPEZOID));

  public static final ElevatorVisualization VISUALS =
      new ElevatorVisualization(
          new Translation3d(0.1, 0.0, 0.1),
          CARRIAGE_OFFSET_METERS,
          new CascadeStages(INTERMEDIATE_STAGES));

  private ElevatorConstants() {}
}
```

What each field means and its unit is in [appendix A](17-appendix-config-records.md).

!!! warning "The elevator boots at the bottom"
    `ElevatorIOTalonFX` sets the encoder to `travel().minimum()` at construction
    (`mechanism/elevator/io/ElevatorIOTalonFX.java:32`). Turn the robot on with the carriage down.
    A pivot is seeded with `startingAngleRadians` the same way
    (`mechanism/pivot/io/PivotIOTalonFX.java:32`), so it must rest on its hard stop at boot.

!!! tip "The numbers here are examples"
    They match the test configs in `MantaLikeConfigs.java`, which copy 6328's 2025 robot Manta. They
    have never been run on an Orion robot. See [page 16](16-open-questions.md).

## Step 2: describe the wrist

```java
public final class WristConstants {
  private static final int MOTOR_ID = 5;
  private static final double REDUCTION = 32.8;
  private static final double MASS_KG = 2.7;
  private static final double CENTER_OF_MASS_METERS = 0.25;
  private static final double MOMENT_OF_INERTIA = 0.02;
  private static final double MIN_RADIANS = Units.degreesToRadians(-87.0);
  private static final double MAX_RADIANS = Units.degreesToRadians(10.8);
  private static final double TOLERANCE_RADIANS = Units.degreesToRadians(1.0);
  private static final double STATOR_AMPS = 60.0;
  private static final double SUPPLY_AMPS = 40.0;
  private static final double KP = 40.0;
  private static final double KD = 0.5;
  private static final double KS = 0.0;
  private static final double CRUISE_RADIANS_PER_SECOND = 6.0;
  private static final double ACCELERATION_RADIANS_PER_SECOND_SQUARED = 30.0;
  private static final double NO_JERK = 0.0;
  private static final double SAME_DIRECTION = 1.0;
  private static final double NO_PITCH_OFFSET = 0.0;

  private static final Gearbox GEARBOX = new Gearbox(DCMotor.getKrakenX60Foc(1), 1, REDUCTION);

  public static final PivotConfig CONFIG =
      new PivotConfig(
          "Wrist",
          new MotorGroupConfig(
              CanMotorIds.single("can_s0", MOTOR_ID),
              GEARBOX,
              false,
              true,
              new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS)),
          MOMENT_OF_INERTIA,
          MASS_KG,
          CENTER_OF_MASS_METERS,
          new SoftLimits(MIN_RADIANS, MAX_RADIANS),
          MIN_RADIANS,
          TOLERANCE_RADIANS,
          FeedforwardFromModel.arm(GEARBOX, MOMENT_OF_INERTIA, MASS_KG, CENTER_OF_MASS_METERS)
              .withFeedback(KP, KD, KS),
          new MotionConstraints(
              CRUISE_RADIANS_PER_SECOND,
              ACCELERATION_RADIANS_PER_SECOND_SQUARED,
              NO_JERK,
              ProfileShape.EXPONENTIAL));

  public static final PivotVisualization VISUALS =
      new PivotVisualization(
          new Transform3d(new Translation3d(0.1, 0.0, 0.2), Rotation3d.ZERO),
          SAME_DIRECTION,
          NO_PITCH_OFFSET);

  private WristConstants() {}
}
```

The wrist angle is radians with 0 horizontal and positive raising the arm
(`mechanism/pivot/PivotConfig.java`, record Javadoc).

## Step 3: build the mechanisms and pick an IO

The robot owns one `PhoenixSignals`. Every Talon FX IO registers its signals there
(`hardware/phoenix/TalonFXMotorGroup.java:148`). `RobotMode` is the robot's own enum.

```java
public class Mechanisms {
  private static final boolean USE_FOC = true;
  private static final double CONTROL_SIGNAL_HZ = 100.0;
  private static final double HEALTH_SIGNAL_HZ = 50.0;
  private static final double L4_HEIGHT_METERS = 1.6;
  private static final double SCORE_ANGLE_RADIANS = -0.5;

  private final PhoenixSignals signals = new PhoenixSignals();
  private final Elevator elevator;
  private final PivotArm wrist;

  public Mechanisms(RobotMode mode, CommandXboxController controller) {
    PhoenixContext phoenix =
        new PhoenixContext(
            new PhoenixSettings(USE_FOC, CONTROL_SIGNAL_HZ, HEALTH_SIGNAL_HZ), signals);
    elevator =
        new Elevator(
            ElevatorConstants.CONFIG,
            elevatorIO(mode, phoenix),
            new ElevatorPoses(ElevatorConstants.VISUALS, ElevatorConstants.MAST_ANGLE_RADIANS));
    wrist =
        new PivotArm(
            WristConstants.CONFIG, wristIO(mode, phoenix), elevator, WristConstants.VISUALS);
    controller.a().onTrue(new MoveToHeight(elevator, L4_HEIGHT_METERS));
    controller.b().onTrue(new MoveToAngle(wrist, SCORE_ANGLE_RADIANS));
  }

  public void refreshSignals() {
    signals.refreshAll();
  }

  private static ElevatorIO elevatorIO(RobotMode mode, PhoenixContext phoenix) {
    return switch (mode) {
      case REAL -> new ElevatorIOTalonFX(ElevatorConstants.CONFIG, phoenix);
      case SIM -> new ElevatorIOSim(ElevatorConstants.CONFIG, SimEnvironment.nominal());
      case REPLAY -> new ElevatorIONone();
    };
  }

  private static PivotIO wristIO(RobotMode mode, PhoenixContext phoenix) {
    return switch (mode) {
      case REAL -> new PivotIOTalonFX(WristConstants.CONFIG, phoenix);
      case SIM -> new PivotIOSim(WristConstants.CONFIG, SimEnvironment.nominal());
      case REPLAY -> new PivotIONone();
    };
  }
}
```

The wrist gets `elevator` as its mount: `PivotArm` takes any `MechanismMount`, and `Elevator` is
one (`mechanism/elevator/Elevator.java`, `mountPose()`). In AdvantageScope the wrist moves with the
carriage. A mechanism on the frame uses `new FixedMount(pose)`.

## Step 4: refresh signals once per loop

In `Robot.java`:

```java
@Override
public void robotPeriodic() {
  mechanisms.refreshSignals();
  CommandScheduler.getInstance().run();
}
```

!!! warning "Exactly once, before the scheduler"
    IO classes only read cached values (`TalonFXMotorGroup.positionRotations()` calls
    `getValueAsDouble()`). If nobody calls `refreshAll()`, every reading stays stale. Calling it
    more than once per loop wastes CAN time.

## Step 5: check it in sim

Run the robot simulation and open AdvantageScope. Each mechanism logs under its `name`; the full
key list is in [appendix B](18-appendix-logged-keys.md). For the elevator look at
`Elevator/PositionMeters`, `Elevator/GoalMeters`, `Elevator/AtGoal` and the component poses
`Elevator/StagePoses` and `Elevator/CarriagePose`.

## Other mechanisms

| Mechanism | Subsystem constructor | Commands |
| --- | --- | --- |
| Roller | `new Roller(RollerConfig, RollerIO, PieceDetector)` | `RunRollerUntilPiece(roller, volts)`, `RunRollerAtVolts(roller, volts)`, `EjectUntilClear(roller, volts)` |
| Flywheel | `new Flywheel(FlywheelConfig, FlywheelIO)` | `SpinUpFlywheel(flywheel, radiansPerSecond)` |

A roller with no sensor uses `new CurrentPieceDetector(thresholdAmps, loopsRequired)`. With a
sensor, give `RollerIOTalonFX` a `PieceSensorIO` and use `SensorPieceDetector`:

```java
new RollerIOTalonFX(
    TunnelConstants.CONFIG,
    phoenix,
    new PieceSensorIOCANrange(new CANrangeConfig("can_s0", TUNNEL_CANRANGE_ID, 0.1, 0.02), phoenix));
```

`PieceSensorIODigital(channel, trippedWhenLow)` reads a DIO beam break. In sim, share one
`PieceSensorIOSim` between `RollerIOSim` and whatever simulates game pieces. A LaserCAN needs a
small class in the robot that implements `PieceSensorIO` (see its Javadoc).

## Optional features

| Feature | How |
| --- | --- |
| Per-stage elevator gains | `ElevatorStages.of(new ElevatorStage(0, mass1, kS1, kG1, kA1), new ElevatorStage(0.57, ...), ...)` as the config's 10th field ([appendix A](17-appendix-config-records.md)) |
| A CANcoder on the pivot | `PivotEncoder.fusedCANcoder(id, magnetOffset, clockwisePositive)` as the config's 11th field |
| Supply lower limit | `new CurrentLimits(stator, 80, 40, 1.5)` |
| Torque-current FOC (Phoenix Pro) | `ControlOutput.TORQUE_CURRENT_FOC` as `MotorGroupConfig`'s 6th field; gains in amps |
| Home against a hard stop | `new HomeToHardStop(elevator, new HomingSettings(-1.5, 20, 0.01, 5, 0), 2.0)` (the timeout is optional; it raises an alert) |
| Move an elevator and a wrist together safely | a superstructure, [page 24](24-add-a-superstructure.md) |
| Slow profile while holding a piece | `new UseMotionConstraints(elevator, SLOW_MOTION)`; switch back with the config's `motion()` |
| Live tuning | `new Elevator(config, io, poses, new DriverStationEnableState(), MechanismTuning.live("Elevator", config.gains(), config.motion(), new LoggedTunableNumbers()))` |
| Realistic sim | `new ElevatorIOSim(config, env, SimPlantOptions.withFriction(new SimFriction(0.2, 0.05)).withMismatch(new PlantMismatch(1.2, 1.1)))` |
| Wrist on the carriage, coupled in sim | `new PivotIOSim(wristConfig, env, SimPlantOptions.IDEAL, elevatorIOSim.carriageMotion())` |
| One pose array for the robot model | `new ComponentPoseLogger("ComponentPoses", new ComponentPoseLayout(sources...))`, sources in `config.json` order; construct it after the mechanisms so it runs after their `periodic` |

When the robot enables, an elevator or pivot holds where it is and a roller or flywheel stops
([page 2](02-concepts.md), section 9).

## Next

Tune it: [page 4](04-tune-a-mechanism.md).
