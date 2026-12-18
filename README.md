# Starforge

Starforge is FRC team 11785 Orion's suite for building robots fast: a library of tested,
robot-independent building blocks, a robot template (coming next), and log tools. Its first user is
the Orion swerve robot.

## Module map

| Path | What it is |
| --- | --- |
| `starforge-lib/` | Pure-Java library built against WPILib 2026, AdvantageKit 26.0.2 and Phoenix 6 26.1.2 |
| `vendordeps/Starforge.json` | Vendordep file for robot projects (Maven site not published yet) |
| `tools/starforge_tools/` | `starforge` command: feedforward fit, mechanism tracking, saveback |
| `tools/common/wpilog.py` | Shim so the old scripts keep importing the reader |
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

### Install

Python 3.10+ with numpy, in a virtual environment inside `tools/`:

```bash
cd tools
python3 -m venv .venv
.venv/bin/pip install -e '.[test]'
.venv/bin/python -m pytest tests
```

Then `tools/.venv/bin/starforge --help` (or activate the venv and run `starforge`). Keys accept an
index for arrays and structs: `RealOutputs/SwerveStates/SetpointsOptimized[1]` is module 0's angle.

### `starforge fit`: feedforward gains from a log

Least squares on `V = kS·sign(v) + kV·v + kA·a (+ kG or kG·cos θ)`, acceleration from a
Savitzky-Golay derivative. Prints each gain with its standard error, R² and residuals; with a motor
and gear ratio it also turns kA into inertia (or mass with `--radius`) and checks kV against the
motor curve.

```bash
starforge fit drive.wpilog --voltage Drive/Module0/DriveAppliedVolts \
    --velocity Drive/Module0/DriveVelocityRadPerSec --window 5:25 \
    --motor krakenx60 --gear-ratio 7.36 --json drive_fit.json
```

Arms: `--gravity arm --angle Arm/PositionRad` (radians, 0 = horizontal). Elevators: `--gravity
elevator`. AdvantageKit inputs log the voltage already applied, which is the default
`--voltage-sample end`; use `start` for logs of commanded volts.

### `starforge track`: how well mechanisms follow their setpoints

Finds setpoint steps and grades each: 10–90% rise time, settle time into a tolerance band,
overshoot and steady-state error. Pools every log per mechanism (median/p95) and flags the last log
when it is worse than the ones before (or than `--baseline` from an earlier `--json`). Exit code 1
on a regression.

```bash
starforge track match1.wpilog match2.wpilog match3.wpilog \
    --pair "steer0=RealOutputs/SwerveStates/SetpointsOptimized[1],Drive/Module0/TurnPosition" \
    --wrap steer0 --markdown report.md --json report.json
```

### `starforge twin`: does the sim model match the robot?

Rolls the model `a = (V − kS·sign(v) − kV·v − kG·g(θ)) / kA` forward from the logged applied
volts, with the same DC-motor plant, gravity loads and stator/battery clamps as the Java sim
(`mechanism/sim`, `FeedforwardFromModel`), and compares it with the measured position and velocity:

- **How big:** the model restarts from the measured state every `--horizon` (0.5 s) and is
  integrated with RK4 (more substeps when kA/kV is short). Position/velocity RMS and max per window,
  and the speed bias (positive: the sim runs fast).
- **Where:** every sample is also predicted one loop ahead, and that local error is binned by
  speed, height or arm angle, direction, accelerating/cruising/braking, voltage, reversals and
  stalls. The regions that carry the mismatch are listed with a hint, e.g. `sim too fast at high
  speed → kV too low or friction missing`, `error grows with height → kG/stage mass wrong`.
- **Fix:** `starforge fit` on the same samples, the model-vs-fitted gains, and the twin error with
  the fitted gains.

Only enabled samples count (`DriverStation/Enabled`). Outputs: a table, `--json`, `--markdown`,
and with matplotlib (`pip install -e '.[plot]'`) `--plot DIR` PNGs of measured vs predicted.

```bash
starforge twin match.wpilog --swerve --params steer=steer.toml --params drive=drive_fit.json --plot plots
starforge twin match.wpilog --mechanism "elevator=Elevator/AppliedVolts,Elevator/PositionMeters,Elevator/VelocityMetersPerSec" \
    --params elevator=elevator.toml --markdown elevator_twin.md
```

`--swerve` checks `steerN`/`driveN` from `Drive/ModuleN/TurnAppliedVolts`, `TurnPosition` (wrapped
at ±π), `TurnVelocityRadPerSec`, `DriveAppliedVolts`, `DrivePositionRad` and
`DriveVelocityRadPerSec`. `--params NAME=PATH` picks a file per mechanism (`steer=` covers every
`steerN`; a bare path covers the rest). A params file is `starforge fit --json` output or JSON/TOML
config; kV/kA may come from the motor and inertia instead, like `FeedforwardFromModel`:

```toml
kS = 0.1
kV = 1.91                 # per `units`
kA = 0.0                  # 0 = not tuned: derived from inertia below
units = "rotation"        # radian | meter | rotation | motor_rotation (Phoenix rotor units)
gravity = "none"          # none | elevator | arm (0 rad = horizontal)
motor = "krakenx60"
gear_ratio = 15.43
inertia = 0.004           # kg·m², or moving mass in kg with radius_m
stator_limit_amps = 60    # per motor: adds the Java sim's stator current clamp
```

Code: `tools/starforge_tools/analysis/twin/` (`rollout.py` integrates, `regions/` bins,
`hints/` explains, `correction.py` refits), `io/twin/` (keys, swerve preset, params files) and
`cli/twin_command.py`.

### `starforge saveback`: write tuned values into Java

Patches `static final double NAME = <number>;` and builder calls such as `.withKP(<number>)`
(named `locator.withKP`), only where a name matches exactly one literal. Shows a diff and writes
nothing without `--write`; unmatched and ambiguous names are listed and make the exit code 1.

```bash
starforge saveback src/main/java --from-fit drive_fit.json --name-prefix DRIVE_ \
    --rename kA=driveGains.withKA --write
starforge saveback src/main/java --from-log tuning.wpilog --rename NetworkInputs/Tuning/Steer/KP=STEER_KP
starforge saveback src/main/java/frc/robot/Constants.java --set STEER_KP=72.5
```

### Older scripts

Python 3 only, no packages:

```bash
python3 -I tools/logcheck/check_health.py LOG.wpilog [LOG.wpilog ...]
python3 -I tools/replay/compare_replay.py LOG_sim.wpilog
```
