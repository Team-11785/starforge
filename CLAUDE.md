# CLAUDE.md

Instructions for AI coding agents working in this repo. People read the same rules in the Book of
Starforge (`docs/`, page 14).

**Start here:** `docs/09-code-map.md` (generated) to find files, then read only what you need. The
Book home is `docs/index.md`; how-tos are pages 3-7, 21 (swerve), 22 (sensors), 23 (LEDs), 24 (superstructure), 25 (align and vision), 26 (operator input and apps), 27 (REV motors), 28 (aim and shoot) and 30 (CAD to sim), internals page 11, open questions page 16.

## What this repo is

Starforge is FRC team 11785 Orion's robot-code suite. `starforge-lib/` is a pure-Java 17 library of
robot-independent building blocks (generic elevator, pivot, roller and flywheel with Talon FX / Sim
/ None IO, a 1 kHz simulated motor controller, feedforward from the motor model, step tests, loop
timing, heading fallback, AprilTag vision with rejection and trust strategies, drive-to-pose). `tools/` is a Python package with the
`starforge` command (`fit`, `track`, `saveback`, `keys`, `graph`, and the sim tooling every robot shares: `ds`, `sim-run`,
`replay-check`, `sim-check`, `operator-relay` for the operator app; `shotmap`; and `cad`, Onshape to constants and an AdvantageScope model) plus one older dependency-free script. The first
user is the Orion swerve robot; the repo is public under the MIT license (github.com/Team-11785/starforge).

## Build and test

```bash
JAVA_HOME=~/wpilib/2026/jdk ./gradlew spotlessApply build test   # format, compile, spotlessCheck, JUnit
JAVA_HOME=~/wpilib/2026/jdk ./gradlew publishToMavenLocal        # robot projects pick it up via mavenLocal()

cd tools
python3 -m venv .venv && .venv/bin/pip install -e '.[test]'      # once; .venv is gitignored
.venv/bin/python -m pytest -q tests                              # includes the code map staleness test

python3 -I tools/codemap.py                                      # regenerate docs/09-code-map.md
python3 -m venv .docs-venv && .docs-venv/bin/pip install -r docs/requirements.txt   # once
.docs-venv/bin/mkdocs build --strict                             # Book site; must have no warnings
docs/build-site.sh                                               # site/ with Javadoc in site/api/
python3 -I tools/book_markdown.py                                # build/Book_of_Starforge.md
.docs-venv/bin/python tools/book_html.py                         # build/Book_of_Starforge.html
```

`build` runs `spotlessCheck`, so unformatted Java, Gradle, JSON or Markdown fails the build. Run
`spotlessApply` first.

## Coding rules

Java (from `ARCHITECTURE.md`, plus team rules):

- No lambdas or method references unless an external API forces it.
- No `//` comments. `/** */` KDoc/Javadoc only for a non-obvious constraint. Self-documenting names.
- One class, record, enum or interface per file. Records (data classes) get their own file.
- Small, focused functions. Every number is a named constant (`private static final`).
- Always import; never write a fully-qualified class name inline.
- Manual dependency injection through constructors. Variation goes behind a strategy interface
  (`HeadingSource`, `PieceDetector`, `GravityLoad`, `SimControl`, `MotionMagicRequest`), not into
  `if`/`switch` branches. No singletons, no static mutable state.
- No allocation per call in code that runs every loop (periodic, IO `updateInputs`, sim steps).
  Reuse arrays and requests. When a convenience method allocates, add an allocation-free form next
  to it (`LimelightBotpose.fillOrientation`).
- Layers: `io` (hardware, `@AutoLog` inputs) / domain (subsystem, config, model) / `sim` /
  `command`. Subsystems talk to hardware only through their IO interface.

Python (`tools/`): one class or dataclass per file; small functions; named constants; no `#`
comments, docstrings only for non-obvious constraints; layers depend downward only:
`cli` -> `analysis` / `source` -> `io`.

## Where things are

| Path | What |
| --- | --- |
| `starforge-lib/src/main/java/org/team11785/starforge/mechanism/` | `elevator`, `pivot`, `roller`, `flywheel` (+ `io`), `config`, `model`, `sim`, `mount`, `command`, `steptest` |
| `.../starforge/hardware/phoenix/` | `TalonFXMotorGroup`, `TalonFXConfigFactory`, `PhoenixSignals` |
| `.../starforge/hardware/rev/` | `SparkMotorGroup`, `SparkConfigFactory` (through the `SparkConfigTarget` adapter), `SparkUnits`, `SparkRetry` |
| `.../starforge/{diagnostics,heading,input,tuning,vision}/` | loop timing, heading sources, `DriveInput` and joystick shaping, characterization math, vision |
| `.../starforge/superstructure/` | states, state graph, safety rules, homing gate, `Superstructure` subsystem and commands |
| `.../starforge/swerve/` | the swerve drive: `Drive`, `SwerveDriveFactory`, `tuner.TunerSwerve`, IOs, maple-sim, tuning tests, PathPlanner |
| `.../starforge/feedback/` | LEDs (`led`: arbiter, patterns, AddressableLED / CANdle / Blinkin IO, built-in status states) and controller `rumble`, all through `FeedbackRequest`s |
| `.../starforge/mechanism/turret/` | cable-wrapped turret: goal selection, field-relative aim, Talon FX / Sim / None IO |
| `.../starforge/aiming/` | shot maps (`ShotMap`, `ballistic`), shoot-on-the-move, the ready gate (`ready`), adapters and sim launcher |
| `.../starforge/simulation/gamepiece/` | season-free maple-sim game pieces: intake zone, holder, launcher |
| `.../starforge/simulation/arena/` | the day-1 field: outer walls from the AprilTag JSON plus game walls, no pieces |
| `.../starforge/operator/` | operator input: `TargetGrid` (targets as data, JSON for the app), logged `OperatorSelection` (NT4 app, button box, sim script), status back to the app, `AlignAndScoreSelected` |
| `.../starforge/runtime/` | `RobotMode` (REAL/SIM/REPLAY from `ROBOT_SIM_MODE`) |
| `starforge-lib/src/test/java/...` | JUnit 5 tests; `mechanism/MantaLikeConfigs.java` holds shared test configs |
| `tools/starforge_tools/{cli,analysis,source,io}/` | `starforge` command layers |
| `tools/tests/` | pytest/unittest tests; `synthetic_signals.py` builds logs with known answers |
| `tools/starforge_tools/io/{driverstation,robotsim}/`, `analysis/{replay,simcheck}/`, `cli/simcheck/` | the shared sim tooling: scripted DS, sim process, replay compare, sim-check grading, `starforge-sim.toml` loading |
| `tools/starforge_tools/io/{onshape,cad,gltf}/`, `analysis/cad/`, `cli/cad/` | `starforge cad`: signed Onshape client (live / offline / recording), joint tree, mechanism numbers, Java and AdvantageScope output |
| `tools/logcheck/`, `tools/common/` | older standalone script and its shim |
| `vendordeps/Starforge.json` | vendordep for robots (Maven site not published yet) |
| `ARCHITECTURE.md` | package tree and rules |
| `docs/` | the Book of Starforge (MkDocs, nav in `mkdocs.yml`); `docs/10-where-is-x.md` is the task-to-file table |
| `tools/codemap.py`, `tools/book_markdown.py`, `tools/book_html.py` | code map generator and Book exports |

Every Java package has a `package-info.java` describing it; the code map reads its first sentence.

## Traps

- WPILib, the command library, AdvantageKit and Phoenix 6 are `compileOnly` in
  `starforge-lib/build.gradle`. The robot supplies the versions. Do not change them to
  `implementation`.
- Units are SI at the mechanism: meters (elevator), radians with 0 horizontal (pivot), rad/s
  (roller, flywheel). Gains are volts per those units. Only `MechanismUnits` /
  `TalonFXConfigFactory` convert to Talon "mechanism rotations". For an elevator one mechanism
  rotation is one meter; for anything rotary it is 2π rad, so a Talon kP is 2π times the per-radian
  kP.
- Tests must not load WPILib JNI. Sim plants extend `MotorPlant` (plain-Java Runge-Kutta), not
  WPILib's `ElevatorSim`/`FlywheelSim`/`DCMotorSim`, whose matrix exponential is native and whose
  `setInputVoltage` reads `RobotController`. Use `SimEnvironment.nominal()` (12 V
  `NominalBattery`) in tests, not `RobotControllerBattery`. Subsystems and commands cannot be
  unit tested (no HAL, no command library on the test classpath): test the logic class and IO sim.
- Sim defaults are ideal and deterministic (`SimPlantOptions.IDEAL`). Friction, model mismatch
  and boot offsets are opt-in.
- REVLib is `compileOnly` too, and not in the vendordep's `requires` (D22). Spark gains are
  converted only by `SparkUnits` (kP ÷ 12, kD × 1000 ÷ 12, RPM); the Spark counts meters or radians
  through its conversion factors, so do not apply the Talon's 2π. REVLib config objects need JNI:
  test Spark mapping through `SparkConfigTarget` with `RecordingSparkConfigTarget`.
- `PhoenixSignals.refreshAll()` must be called once per loop by the robot, at the top of
  `robotPeriodic` before the scheduler. It refreshes one group per CAN bus. IO classes only
  register signals; they never refresh.
- Do not update `vendordeps/Starforge.json` or version numbers in `gradle.properties` blindly. The
  Maven URL in the vendordep (`team-11785.github.io/starforge/repo`) is not live yet.
- LGPL code (for example from YAMS) must live in its own Gradle module with attribution, never in
  `starforge-lib`.
- Spotless formats every `*.md`, `*.json` and `*.gradle` outside `build/`, `.venv/`, `.docs-venv/`
  and `site/` (`build.gradle`). Add new generated or vendored folders to those excludes.
- Book pages have stable numbers. Do not renumber; add a new number and put it in `mkdocs.yml` nav
  and the contents table in `docs/index.md`. Link pages by file name (`03-add-a-mechanism.md`);
  `mkdocs build --strict` fails on a broken link.
- Robots run the sim tooling through their own `tools/starforge.sh` wrapper and
  `tools/starforge-sim.toml`. A change to the toml format or the CLI flags breaks Orion, Manta and
  the template: keep old keys working or update all three (D19).
- Replay safety: control logic never reads `Timer.getFPGATimestamp()`, `RobotController` or
  `System.nanoTime()` directly. Inject a `MicrosecondClock` (`ReplayedClock` by default;
  `FpgaClock` only for measurements such as loop timing) and log any other roboRIO read as
  `@AutoLog` inputs first, like `LoggedBatteryMonitor` (decision D20). WPILib `Timer` objects
  replay; `Timer.getFPGATimestamp()` does not.
- `MechanismStepTest` and `MeasureStepResponse` use the WPILib `Timer`, so they run on a robot or
  in robot sim, not in plain JUnit. Test the grading math through `StepResponseTracker` instead.

## Verify a change

1. `JAVA_HOME=~/wpilib/2026/jdk ./gradlew spotlessApply build test` passes.
2. If `tools/` changed: `cd tools && .venv/bin/python -m pytest -q tests` passes.
3. New behavior has a test next to the matching package under `src/test/java` or `tools/tests`.
4. New package: add `package-info.java`. New or moved file: run `python3 -I tools/codemap.py`
   (the pytest suite fails while page 9 is stale). New class or command: update `ARCHITECTURE.md`,
   `docs/10-where-is-x.md`, the matching Book page and appendix, with file:line or test-name
   evidence; mark anything unverified *(inferred)* and list unknowns on page 16.
5. If `docs/` or `mkdocs.yml` changed: `.docs-venv/bin/mkdocs build --strict` passes.

## Commit messages

Short title, blank line, then bullets that start with Add, Remove, Edit or Modify, each a short
sentence. No AI attribution lines (`Co-Authored-By`, "Generated with").

```
Add pivot gravity offset

- Add PivotConfig field for the center-of-mass angle offset
- Edit ArmPlant to apply the offset to gravity
```
