# The Book of Starforge

Starforge is the robot-code suite of FRC team 11785 Orion: a Java library of tested,
robot-independent building blocks, and Python tools that read robot logs. This Book explains how
to use it, how it works inside, and why it is built the way it is.

**Who it is for.** Students on Orion who write robot code (no prior knowledge needed: page 2 explains
the ideas one at a time), mentors who review code and tune mechanisms, and AI coding agents (page
14 holds their rules, the same text as `CLAUDE.md`).

**How to read it.** New to Starforge: read pages 1, 2 and 3 in order (page 21 for a swerve drive),
then the page for your task (page 24 to move several mechanisms together).
Looking for code: start at the [code map](09-code-map.md) (page 9, generated from the source).
Every page is a reference with evidence inline: a file and line (`Elevator.java:32`, library paths
are relative to `starforge-lib/src/main/java/org/team11785/starforge/`) or a test name
(`ElevatorIOSimTest.softLimitStopsFullVoltageAtTheTop`). Anything not checked against code or a
test is marked *(inferred)*. Page numbers are stable ids: links and chats can say "page 11" and stay
right when pages are added.

**Other formats.** The Book also builds as one Markdown file and as one self-contained HTML file
that can be emailed ([page 1](01-getting-started.md#build-this-book)).

## Contents

### Part 1: Using Starforge (pages 1-7, 21-28 and 30)

| # | Page | Covers |
| --- | --- | --- |
| 1 | [Getting started](01-getting-started.md) | Install WPILib and Python, build, run the tests, use the library from a robot, build this Book |
| 2 | [Concepts](02-concepts.md) | IO layers, logging and replay, Real/Sim/None IO, units with worked examples, kS/kG/kV/kA/kP/kD, motion profiles, the sim, step tests |
| 3 | [Add a mechanism](03-add-a-mechanism.md) | Wire an elevator and a wrist on its carriage into a robot, with compiled example code |
| 21 | [Add a swerve drive](21-add-a-swerve-drive.md) | TunerSwerve wiring, the gyro list, maple-sim, the day-1 field, tuning tests T1/T3/T4, SysId, PathPlanner, `StarforgeAutoLogOutputs.allow()` |
| 22 | [Add a sensor](22-add-a-sensor.md) | Distance sensors, absolute and relative encoders, limit switches; seed and check vs Systemcore-side control; piece detection from distance |
| 23 | [Add LEDs and driver feedback](23-add-leds-and-feedback.md) | LED strip, CANdle or Blinkin through a priority arbiter; built-in robot status states; controller rumble; AdvantageScope keys; allocation and timing |
| 24 | [Add a superstructure](24-add-a-superstructure.md) | States, a state graph and safety rules that move an elevator, pivot and roller together; boot homing, re-home, `starforge graph` |
| 25 | [Align and vision](25-align-and-vision.md) | Cameras, vision rejection and std-dev rules with the math, tuning trust, drive-to-pose and align assist wiring, AdvantageScope layout |
| 26 | [Operator input and apps](26-operator-input-and-apps.md) | Scoring targets as a data grid, the logged operator selection, the Android operator app over USB (`starforge operator-relay`), a button box, the rules warning |
| 27 | [Use REV motors](27-use-rev-motors.md) | SPARK MAX / Flex with NEO, Vortex and NEO 550 for each mechanism, MAXSwerve, units on the Spark, CTRE vs REV differences, CAN load |
| 28 | [Aim and shoot](28-aim-and-shoot.md) | A cable-wrapped turret, shot maps vs physics, shoot-on-the-move with a worked example, the ready gate, tuning with `starforge shotmap` |
| 30 | [From CAD to sim](30-from-cad-to-sim.md) | `starforge cad`: an Onshape assembly to mechanism constants (mass, center of mass, inertia, limits, gear ratio) and an AdvantageScope robot with moving components; CAD conventions; limits |
| 31 | [WPILib 2027 and Systemcore](31-wpilib-2027.md) | The changes that compile and then do the wrong thing, pose conversion, renamed classes, vendor status, building AdvantageKit |
| 32 | [Follow a path](32-follow-a-path.md) | A curved auto from points in code, how grip sets its speed, following it, logged keys |
| 4 | [Tune a mechanism](04-tune-a-mechanism.md) | The tuning loop: model gains, step test, SysId, `starforge fit`, `saveback`, `track` |
| 5 | [Use the tools](05-use-the-tools.md) | Every `starforge` command with a real run and its output; the sim and replay checks robots run (`ds`, `sim-check`, `replay-check`); the older log script |
| 6 | [Add an IO implementation](06-add-an-io-implementation.md) | Support another motor controller (SparkMax as the example) |
| 7 | [Write a test](07-write-a-test.md) | JUnit and pytest tests that run with no robot and no native libraries |

### Part 2: Inside Starforge (pages 8-14)

| # | Page | Covers |
| --- | --- | --- |
| 8 | [Architecture](08-architecture.md) | What belongs in the library, layers, one robot loop, loop timing, the heading chain, vision trust, rules |
| 9 | [Code map](09-code-map.md) | Generated: every package with its purpose, files and tests; "start here by topic" |
| 10 | [Where is X?](10-where-is-x.md) | Task to file, for every package and tool |
| 11 | [Phoenix and sim internals](11-phoenix-and-sim-internals.md) | Talon FX configuration and signals; the simulated motor controller, limits, plants and profiles |
| 12 | [Decisions](12-decisions.md) | Decision log: name, scope, Java, Maven, licensing, tools, maple-sim, heading, steer gains, superstructure (D10, replaced by D18), swerve in the library, Tuner X adapter, optional vendordeps, superstructure state graph (D18), LED and rumble arbiter, seed and check, hardware limits, vision and align in the library, shared sim tooling in the library (D19), replayed time for control logic (D20), operator selection as a logged input with the grid as data (D21), REV Sparks as a second vendor (D22), aiming with shot maps and a virtual target (D23), CAD to sim from Onshape as constants, not configs (D24) |
| 13 | [Java API](13-java-api.md) | The generated Javadoc reference and how it is built |
| 14 | [For AI agents](14-for-ai-agents.md) | The `CLAUDE.md` rules: commands, coding rules, traps, how to verify, commit style |

### Reference (pages 15, 16 and 29)

| # | Page | Covers |
| --- | --- | --- |
| 15 | [Glossary](15-glossary.md) | FRC, controls and sim terms |
| 16 | [Open questions](16-open-questions.md) | What is unknown, unmeasured or undecided, with what would answer it |
| 29 | [Test record](29-test-record.md) | What ran on which robot (Manta, Orion, template) at which level: unit, sim, replay, hardware |

### Appendices: full reference tables (pages 17-20)

| # | Appendix | Covers |
| --- | --- | --- |
| 17 | [A. Config records](17-appendix-config-records.md) | Every config record, every field, its unit |
| 18 | [B. Logged keys](18-appendix-logged-keys.md) | Every key each mechanism, the step test and the swerve drive log |
| 19 | [C. CLI flags](19-appendix-cli-flags.md) | Every flag of `fit`, `track`, `saveback`, `keys`, `graph`, `ds`, `sim-run`, `replay-check`, `sim-check`, `operator-relay`, the `starforge-sim.toml` format, defaults and exit codes |
| 20 | [D. Motor catalog](20-appendix-motor-catalog.md) | The motors `starforge fit --motor` knows, and how the library models motors |

## Keep the Book true

When you change code, change the page that describes it in the same commit, and rerun
`python3 -I tools/codemap.py`. If a page says something the code does not do, the page is wrong:
fix it, or move the question to [page 16](16-open-questions.md).
