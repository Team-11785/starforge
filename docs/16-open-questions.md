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
- **Orion's drive kV units.** Known: the library sets the drive `SensorToMechanismRatio` to the
  drive ratio, so drive Slot0 is per wheel rotation, and the startup check prints an expected kV of
  0.879 V/(rot/s) for Orion's Kraken X60 at 7.36:1 while `TunerConstants` has 0.124 (a per-rotor
  figure). Missing: which one the real Talons need. Would answer it: drive SysId on the robot, then
  `starforge fit`.
- **Drive wheel inertia.** The robot passes 0.025 kg·m² (the AdvantageKit template's figure) to
  `DriveMotorModel`; nobody has measured it. The robot mass dominates the expected kA anyway.

## Simulation

- **Jerk and the Expo cruise cap are not simulated** (`MotionConstraints.java:9`,
  `ExponentialSetpoints.java:10`).
- **Per-loop allocation in sims and poses** (`TrapezoidSetpoints.java:30`, `PivotArm.java:103`,
  `ElevatorPoses.java:47`). Not measured whether it matters on the roboRIO.
- **maple-sim pin.** Robots stay on 0.4.0-beta because the newer published URL points at a missing
  jar ([page 12](12-decisions.md), D7). Would answer it: check each new maple-sim release.

- **Mechanism sim volts are the last sub-step.** The swerve sim now logs loop-average volts
  (`LoopVoltageAverage`), but the mechanism sims still log the last 1 ms sub-step's volts
  (`SimMotorDriver.appliedVolts`, [appendix B](18-appendix-logged-keys.md)). The twin check on an
  elevator or pivot sim may see the same steer-like misfit.
- **Drive twin misses by about 13 rad/s.** With the steer volts fixed the steer twin fits
  (R² 0.94-0.996), but `starforge twin --swerve` still misses the drive by ~13 rad/s rms with a
  +30% speed bias, with either the old params or the `DriveMotorModel` gains. Known: a
  single-wheel model ignores maple-sim's chassis dynamics, wheel slip and wall contacts. Missing: a
  drive twin model that shares one body between the four wheels.
- **Game-piece bridge untried on a robot.** `simulation.gamepiece` is unit-tested but no robot uses
  it yet; Manta still has its own `CoralSimulation`. Season scoring targets go in a custom
  `ProjectileFactory` *(inferred: not tried with `ReefscapeCoralOnFly`)*.
- **`PhoenixRetry` alerts stay up.** An alert raised at boot stays set for the whole run even if a
  later retry succeeds. Probably right for setup calls; not decided.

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
  uses rotations while everything else uses radians (`tuning/FeedforwardGains.java:7`). When to use
  which is written down on [page 5](05-use-the-tools.md); merging them is still open.
- **Who owns `PieceSensorIO`.** A `PieceSensorIO` for mechanisms is being added in
  `mechanism.roller`; the sim game-piece bridge exposes its own `HeldPieceSensor` so the two do not
  depend on each other. An adapter between them is still to write.
- **Flywheel `runVoltage` keeps the old goal.** `Flywheel.runVoltage` (`Flywheel.java:41`) does not
  change `goalRadiansPerSecond`, so `AtGoal` is logged against a goal the flywheel is no longer
  chasing.

## Tools

- **NIS and shot maps** are planned tools ([page 12](12-decisions.md), D6) with no design yet.
