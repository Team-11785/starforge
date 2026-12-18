# Starforge

Starforge is FRC team 11785 Orion's robot-code suite: a pure-Java library of tested,
robot-independent building blocks (`starforge-lib/`), and Python log tools (`tools/`, the
`starforge` command: `fit`, `track`, `twin`, `saveback`, `keys`, `graph`, and the sim tooling `ds`,
`sim-run`, `replay-check`, `sim-check`). Its first user is the Orion swerve robot.

**Read the Book of Starforge** for everything else: start at [`docs/index.md`](docs/index.md), or
build the site (below). AI agents: read [`CLAUDE.md`](CLAUDE.md) first.

| Path | What it is |
| --- | --- |
| `starforge-lib/` | The library, built against WPILib 2026.2.1, AdvantageKit 26.0.2 and Phoenix 6 26.1.2 (`gradle.properties`) |
| `tools/starforge_tools/` | The `starforge` command |
| `tools/logcheck/` | Older dependency-free log script (`check_health.py`) |
| `vendordeps/Starforge.json` | Vendordep for robots (Maven site not published yet) |
| `docs/`, `mkdocs.yml` | The Book of Starforge |
| `ARCHITECTURE.md` | Package tree and code rules |

## Tools: which feedforward fit?

`starforge fit` fits a log off the robot (kS, kV, kA, kG with error bars, in the log's units).
`tuning/FeedforwardFit` fits kS and kV on the robot in volts per rotation per second. Use `fit` for
gains you save back into Java; see `docs/05-use-the-tools.md`.

## Build and test

```bash
JAVA_HOME=~/wpilib/2026/jdk ./gradlew spotlessApply build test
JAVA_HOME=~/wpilib/2026/jdk ./gradlew publishToMavenLocal

cd tools
python3 -m venv .venv
.venv/bin/pip install -e '.[test]'
.venv/bin/python -m pytest -q tests
```

The tests need no robot and no WPILib native libraries.

## Use it from a robot

After `publishToMavenLocal`, in the robot's `build.gradle`:

```groovy
repositories {
    mavenLocal()
}

dependencies {
    implementation "org.team11785.starforge:starforge-lib:0.1.0-SNAPSHOT"
}
```

WPILib (including the command library), AdvantageKit and Phoenix 6 are `compileOnly`, so the
robot's own versions run; the swerve sim also needs maple-sim 0.4.0-beta, `swerve.pathplanner`
needs PathPlannerLib, and the NavX IO needs Studica. Wiring a mechanism:
[page 3 of the Book](docs/03-add-a-mechanism.md).

## Wiring a swerve drive

Generate `TunerConstants` with Phoenix Tuner X, then in the robot's composition root:

```java
TunerSwerve swerve = new TunerSwerve(TunerConstants.kCANBus, TunerConstants.DrivetrainConstants,
    TunerConstants.kSpeedAt12Volts.in(MetersPerSecond), List.of(TunerConstants.FrontLeft,
        TunerConstants.FrontRight, TunerConstants.BackLeft, TunerConstants.BackRight));
Lock odometryLock = new ReentrantLock();
PhoenixContext phoenix = new PhoenixContext(new PhoenixSettings(false, 50.0, 10.0), signals,
    new PhoenixOdometryThread(swerve.canBus().isNetworkFD(), 250.0, odometryLock));
ModuleIO[] modules = swerve.talonFXModuleIOs(phoenix);
List<NamedGyro> gyros =
    List.of(new NamedGyro(swerve.pigeon2(GyroMountPose.FLAT_FACING_FORWARD, phoenix), "Pigeon2"));
phoenix.odometryThread().start();
Drive drive = SwerveDriveFactory.create(modules, gyros, swerve.driveConfig(), odometryLock);
drive.setDefaultCommand(new JoystickDrive(drive, controller));
PathPlannerSetup.configure(drive, swerve.driveConfig(), PATH_PLANNER_SETTINGS);
```

In the `Robot` constructor call `StarforgeAutoLogOutputs.allow()` so AdvantageKit logs the drive's
`@AutoLogOutput`s (`Odometry/Robot`, `SwerveStates/Measured`). For sim, build the body with
`MapleDrivetrainFactory.create(new MapleDrivetrainSpec(swerve.driveConfig(),
swerve.moduleSimSpec(motor, motor), swerve.steerControlSpec(), chassis, steerKa, COTS.ofPigeon2()),
startPose)`, put it on `new SimulatedField(new Arena2026Rebuilt(), drivetrain)`, and use
`ModuleIOSim`/`GyroIOSim`; for replay use `ModuleIONone`/`GyroIONone`. The Orion robot's
`di/` package is a complete example of all three.


## Build the Book

```bash
python3 -m venv .docs-venv
.docs-venv/bin/pip install -r docs/requirements.txt
.docs-venv/bin/mkdocs serve                  # preview at http://127.0.0.1:8000
docs/build-site.sh                           # site/ with the Javadoc in site/api/
python3 -I tools/book_markdown.py            # build/Book_of_Starforge.md
.docs-venv/bin/python tools/book_html.py     # build/Book_of_Starforge.html (one file, works offline)
```
