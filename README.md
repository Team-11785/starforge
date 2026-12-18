# Starforge

Starforge is FRC team 11785 Orion's suite for building robots fast: a library of tested,
robot-independent building blocks, a robot template (coming next), and log tools. Its first user is
the Orion swerve robot.

## Module map

| Path | What it is |
| --- | --- |
| `starforge-lib/` | Pure-Java library built against WPILib 2026, AdvantageKit 26.0.2 and Phoenix 6 26.1.2 |
| `vendordeps/Starforge.json` | Vendordep file for robot projects (Maven site not published yet) |
| `tools/common/wpilog.py` | Dependency-free `.wpilog` reader shared by the tools |
| `tools/logcheck/check_health.py` | Health report: loop overruns, stage times, brownouts, battery, CAN, motor temps |
| `tools/replay/compare_replay.py` | Checks an AdvantageKit replay log matches the original outputs |

## Library packages

| Package | Contents |
| --- | --- |
| `org.team11785.starforge.mechanism.elevator` | `Elevator`, `ElevatorConfig`, stage kinematics and poses; `.io` TalonFX/Sim/None |
| `org.team11785.starforge.mechanism.pivot` | `PivotArm`, `PivotConfig`, `PivotVisualization`; `.io` TalonFX/Sim/None |
| `org.team11785.starforge.mechanism.roller` | `Roller`, `RollerConfig`, piece detectors; `.io` TalonFX/Sim/None |
| `org.team11785.starforge.mechanism.flywheel` | `Flywheel`, `FlywheelConfig`; `.io` TalonFX/Sim/None |
| `org.team11785.starforge.mechanism.command` | `MoveToHeight`, `MoveToAngle`, `RunRollerUntilPiece`, `SpinUpFlywheel` |
| `org.team11785.starforge.mechanism.steptest` | `MechanismStepTest`: scored PASS/FAIL step for any mechanism |
| `org.team11785.starforge.mechanism.config` | Config records: motors, gearbox, gains, Motion Magic, soft limits, units |
| `org.team11785.starforge.mechanism.model` | `FeedforwardFromModel` (kG, kV, kA from the motor model), gravity loads |
| `org.team11785.starforge.mechanism.sim` | Simulated motor controller (Talon math at 1 kHz) over WPILib plants |
| `org.team11785.starforge.mechanism.mount` | `MechanismMount`: chains component poses (pivot on a carriage) |
| `org.team11785.starforge.hardware.phoenix` | `PhoenixSignals` (one refresh per bus per loop), `TalonFXMotorGroup` |
| `org.team11785.starforge.diagnostics` | `LoopStageTimer`, `TimedStage`, `StageDurationRecorder`, clocks |
| `org.team11785.starforge.heading` | `HeadingSource`, `FallbackHeading`, `EncoderHeading`, `T265Trust` |
| `org.team11785.starforge.input` | `JoystickShaping` |
| `org.team11785.starforge.tuning` | Step response, wheel radius, spin correction, feedforward fit math |
| `org.team11785.starforge.vision` | `PoseObservation`, `PoseObservationType` |
| `org.team11785.starforge.vision.trust` | `VisionTrust`, `MeasurementStdDevs` |
| `org.team11785.starforge.vision.limelight` | `LimelightBotpose` array parsing |

## Adding it to a robot project

For now Starforge lives in your local Maven repository.

1. Publish it: `JAVA_HOME=~/wpilib/2026/jdk ./gradlew publishToMavenLocal`
2. In the robot's `build.gradle`:

```groovy
repositories {
    mavenLocal()
}

dependencies {
    implementation "org.team11785.starforge:starforge-lib:0.1.0-SNAPSHOT"
}
```

WPILib (including the command library), AdvantageKit and Phoenix 6 are `compileOnly` in the
library, so the robot's own versions run. The robot needs the WPILibNewCommands, AdvantageKit and
Phoenix 6 vendordeps.

## Wiring a mechanism

```java
PhoenixSignals signals = new PhoenixSignals();
PhoenixContext phoenix = new PhoenixContext(new PhoenixSettings(true, 100.0, 50.0), signals);
ElevatorIO io =
    switch (mode) {
      case REAL -> new ElevatorIOTalonFX(ElevatorConstants.CONFIG, phoenix);
      case SIM -> new ElevatorIOSim(ElevatorConstants.CONFIG, SimEnvironment.nominal());
      case REPLAY -> new ElevatorIONone();
    };
Elevator elevator =
    new Elevator(ElevatorConstants.CONFIG, io, new ElevatorPoses(ElevatorConstants.VISUALS, MAST));
PivotArm wrist = new PivotArm(WristConstants.CONFIG, wristIO, elevator, WristConstants.VISUALS);
controller.a().onTrue(new MoveToHeight(elevator, L4_HEIGHT_METERS));
```

Call `signals.refreshAll()` once at the top of `robotPeriodic`, before the scheduler. Start gains
from the model: `FeedforwardFromModel.elevator(gearbox, drumRadius, mass, mastAngle).withFeedback(kP,
kD, kS)`.

Later, once the Maven site is up, copy `vendordeps/Starforge.json` into the robot's `vendordeps/`
instead.

## Building

```bash
JAVA_HOME=~/wpilib/2026/jdk ./gradlew spotlessApply build test publishToMavenLocal
```

The tests need no WPILib native libraries. The flywheel and roller sims integrate with Runge-Kutta
(`RungeKuttaFlywheelSim`, `RungeKuttaDCMotorSim`) so they avoid WPILib's native matrix exponential.

## Tools

Python 3 only, no packages:

```bash
python3 -I tools/logcheck/check_health.py LOG.wpilog [LOG.wpilog ...]
python3 -I tools/replay/compare_replay.py LOG_sim.wpilog
```
