# Starforge

**Tested building blocks and tools for FRC robot code, from FRC team 11785 Orion.**

📖 **The Book of Starforge (docs): https://team-11785.github.io/starforge/**

Starforge lets a team go from robot CAD to a tuned robot that is verified in simulation, and keeps
what works in sim working on the real robot. Every season you write only what is new about the
game (mechanism numbers, superstructure states, scoring positions, autos); everything else is a
tested library part.

| Part | What it gives you |
| --- | --- |
| Drive | Swerve on CTRE (Tuner X adapter) or REV (MAXSwerve), heading chain (Pigeon 2, T265, encoders), drive-to-pose, align assist |
| Mechanisms | Elevator (staged), pivot, roller, flywheel, turret, each with real, sim and replay IO, homing and live tuning |
| Coordination | Superstructure: states, a state graph with safety rules, boot homing |
| Sensing | AprilTag vision (Limelight, PhotonVision) with rejection rules, distance sensors, encoders, limit switches |
| Scoring | Shot maps, shoot-on-the-move, a ready-to-shoot gate; operator target grid and an Android operator app |
| Feedback | LEDs (CANdle, addressable strip, Blinkin) and rumble through one priority arbiter |
| Simulation | Physics for every mechanism, maple-sim field and game pieces, a day-1 field for a new game |
| Tools | `starforge` CLI: `fit`, `track`, `twin`, `saveback`, `graph`, `shotmap`, scripted sim and replay checks |

Everything runs the same code on the robot, in sim and in AdvantageKit replay.

## Status: v0.9, complete in simulation

Starforge is proven in simulation, not yet on a real robot. Its proof robot is **Manta**, FRC 6328's
2025 robot rebuilt in sim entirely on the library: step tests, an L4 auto, floor intake,
superstructure, align, vision and LEDs all pass, and replay matches exactly. The
[test record](https://team-11785.github.io/starforge/29-test-record.html) lists what ran on which
robot at which level. v1.0 follows the first robot day on Orion.

AI agents: read [`CLAUDE.md`](CLAUDE.md) first.

| Path | What it is |
| --- | --- |
| `starforge-lib/` | The library, built against WPILib 2027.1-1.0-beta, AdvantageKit `main` and Phoenix 6 27.0.0-beta-1 (`gradle.properties`) |
| `tools/starforge_tools/` | The `starforge` command |
| `vendordeps/Starforge.json` | Vendordep for robots (Maven site not published yet) |
| `docs/`, `mkdocs.yml` | The Book of Starforge |
| `ARCHITECTURE.md` | Package tree and code rules |

## Tools: which feedforward fit?

`starforge fit` fits a log off the robot (kS, kV, kA, kG with error bars, in the log's units).
`tuning/FeedforwardFit` fits kS and kV on the robot in volts per rotation per second. Use `fit` for
gains you save back into Java; see `docs/05-use-the-tools.md`.

## Build and test

```bash
JAVA_HOME=~/wpilib/2027/jdk ./gradlew spotlessApply build test
JAVA_HOME=~/wpilib/2027/jdk ./gradlew publishToMavenLocal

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
robot's own versions run; the swerve sim uses the bundled `starforge-maple-sim`, `swerve.pathplanner`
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
    List.of(new NamedGyro(swerve.pigeon(GyroMountPose.FLAT_FACING_FORWARD, phoenix), "Pigeon"));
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

## License

Starforge is released under the [MIT License](LICENSE). Swerve and odometry files adapted from
AdvantageKit's templates stay under AdvantageKit's BSD license
([`AdvantageKit-License.md`](AdvantageKit-License.md)) and keep its header.
`maple-sim/` is a port of [maple-sim](https://github.com/Shenzhen-Robotics-Alliance/maple-sim) and
keeps the licenses next to it.
