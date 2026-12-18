# 16. Open questions

What is not known, not measured or not decided yet. Each entry says what is known, what is
missing, and what would answer it. When one is answered, move the answer to the right page (and to
[page 12](12-decisions.md) if it is a decision) and delete it here.

## Gains and hardware

- **No Starforge gain has run on an Orion robot.** Known: the test configs in
  `starforge-lib/src/test/java/org/team11785/starforge/mechanism/MantaLikeConfigs.java` copy 6328's
  2025 robot Manta, and the sim tests pass with them. Missing: any run on real hardware. Would
  answer it: step tests and a SysId run on the first Orion mechanism, then `starforge fit` and
  `track` ([page 4](04-tune-a-mechanism.md)).
- **How close the sim is to a real mechanism.** Known: the sim runs the Talon's control math
  ([page 11](11-phoenix-and-sim-internals.md)). Missing: a side-by-side of a sim step and a robot step
  with the same gains. Would answer it: run `MechanismStepTest` in both and compare with
  `starforge track`.
- **Test pivot center of mass.** `MantaLikeConfigs` gives the pivot a length of 7.2 in and a center
  of mass 10 in from the axis (`MantaLikeConfigs.java:46-47`), farther out than the arm is long.
  Maybe it models a heavy end effector; nobody has checked.
- **CANcoder / absolute encoders.** Pivot IOs use the rotor sensor seeded with
  `startingAngleRadians` at boot (`PivotIOTalonFX.java:32`). There is no support for a CANcoder or
  other absolute encoder, so a pivot that does not boot on its hard stop starts with a wrong angle.
- **SparkMax and other controllers.** Only Talon FX IOs exist ([page 6](06-add-an-io-implementation.md)).
  Whether Orion will use REV motors is open.
- **Phoenix setup failures are silent.** `PhoenixRetry` gives up after 5 tries without reporting
  (`PhoenixRetry.java:8`). Missing: an alert or log entry when a configuration was never applied.

## Simulation

- **Jerk and the Expo cruise cap are not simulated** (`MotionConstraints.java:9`,
  `ExponentialSetpoints.java:10`).
- **Per-loop allocation in sims and poses** (`TrapezoidSetpoints.java:30`, `PivotArm.java:103`,
  `ElevatorPoses.java:47`). Not measured whether it matters on the roboRIO.
- **maple-sim pin.** Robots stay on 0.4.0-beta because the newer published URL points at a missing
  jar ([page 12](12-decisions.md), D7). Would answer it: check each new maple-sim release.

## Design

- **Kotlin trial.** Not decided whether to try Kotlin for the library. Would answer it: measure
  startup time and loop time of a Kotlin build on a roboRIO.
- **Superstructure.** Not decided: our own state graph now, or WPILib Commands v3 later
  ([page 12](12-decisions.md), D10).
- **SysId helper.** Starforge has no SysId command; robots write their own
  ([page 4](04-tune-a-mechanism.md)).
- **Two step-result records.** `tuning/SteerStepResult` (degrees) and `tuning/StepResponse` (any
  unit) hold the same three numbers. `StepResponseTracker` returns both. One could go.
- **Two feedforward fits.** `tuning/FeedforwardFit` (kS, kV in volts per rotation per second,
  on the robot) and `starforge fit` (kS, kV, kA, kG, in the log's units) overlap. The library one
  uses rotations while everything else uses radians (`tuning/FeedforwardGains.java:7`).
- **`FallbackHeading` starts at zero.** It begins with `usingPrimary = false`
  (`heading/FallbackHeading.java:13`), so the first sample with the primary connected re-seeds and
  the output starts at 0 instead of the primary's raw heading. `HeadingSource` asks for a raw heading.
  Probably fine because odometry zeroes the heading, but not documented as intended.
- **Flywheel `runVoltage` keeps the old goal.** `Flywheel.runVoltage` (`Flywheel.java:41`) does not
  change `goalRadiansPerSecond`, so `AtGoal` is logged against a goal the flywheel is no longer
  chasing.

## Tools

- **`check_health.py` only knows drive motors.** It reads temperatures from
  `Drive/ModuleN/(Drive|Turn)TempCelsius` (`tools/logcheck/check_health.py:29`). Starforge mechanisms
  log `<Name>/TemperatureCelsius`, which it does not check.
- **`saveback --write` with failures.** It writes the matched values even when other names are
  unmatched or ambiguous (`tools/starforge_tools/cli/saveback_command.py:77`).
- **NIS and shot maps** are planned tools ([page 12](12-decisions.md), D6) with no design yet.
