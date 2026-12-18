# Starforge

Starforge is FRC team 11785 Orion's suite for building robots fast: a library of tested,
robot-independent building blocks, a robot template (coming next), and log tools. Its first user is
the Orion swerve robot.

## Module map

| Path | What it is |
| --- | --- |
| `starforge-lib/` | Pure-Java library built against WPILib 2026 and AdvantageKit 26.0.2 |
| `vendordeps/Starforge.json` | Vendordep file for robot projects (Maven site not published yet) |
| `tools/common/wpilog.py` | Dependency-free `.wpilog` reader shared by the tools |
| `tools/logcheck/check_health.py` | Health report: loop overruns, stage times, brownouts, battery, CAN, motor temps |
| `tools/replay/compare_replay.py` | Checks an AdvantageKit replay log matches the original outputs |

## Library packages

| Package | Contents |
| --- | --- |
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

WPILib and AdvantageKit are `compileOnly` in the library, so the robot's own versions run.

Later, once the Maven site is up, copy `vendordeps/Starforge.json` into the robot's `vendordeps/`
instead.

## Building

```bash
JAVA_HOME=~/wpilib/2026/jdk ./gradlew spotlessApply build test publishToMavenLocal
```

The tests need no WPILib native libraries.

## Tools

Python 3 only, no packages:

```bash
python3 -I tools/logcheck/check_health.py LOG.wpilog [LOG.wpilog ...]
python3 -I tools/replay/compare_replay.py LOG_sim.wpilog
```
