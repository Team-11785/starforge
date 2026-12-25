# 12. Decisions

Why Starforge is the way it is. Each entry: the decision, why, and what it means for you. Add a new
entry at the bottom when the team decides something; do not rewrite old entries, add a new one that
replaces them.

## D1. Name the suite Starforge

- **Date:** 2026-12-18
- **Decision:** the suite (library, template, tools) is called Starforge. Packages are
  `org.team11785.starforge.*`; the Maven group is `org.team11785.starforge` (`gradle.properties`).
- **Why:** one name for every part, instead of `orion-lib`, `orion-tools` and so on.
- **Consequences:** new repos and modules are named `starforge-*`.

## D2. Private first, Orion robot first, publish later

- **Date:** 2026-12-18
- **Decision:** Starforge stays internal to team 11785 for now. The Orion swerve robot is its first
  user. Publishing for other teams comes later.
- **Why:** prove it on our own robot before others depend on it.
- **Consequences:** APIs may still change without notice. Anything copied in must allow a later
  public release (see D5).

## D3. Pure Java library; Kotlin undecided

- **Date:** 2026-12-18
- **Decision:** `starforge-lib` is pure Java 17 (`starforge-lib/build.gradle`). Whether to try
  Kotlin is not decided.
- **Why:** every FRC student and tool knows Java; Kotlin's cost on the roboRIO has not been
  measured.
- **Consequences:** write Java. The Kotlin question is on [page 16](16-open-questions.md).

## D4. Gradle library now, vendordep on GitHub Pages Maven later

- **Date:** 2026-12-18
- **Decision:** robots use the library through `publishToMavenLocal` today. Later a Maven repo on
  GitHub Pages (`https://team-11785.github.io/starforge/repo`) serves it, and robots install
  `vendordeps/Starforge.json` like any vendor library.
- **Why:** the same path PathPlannerLib and other community libraries use; no server to run.
- **Consequences:** the vendordep's Maven URL is not live yet. The docs site shares that GitHub Pages
  site, so the site build must leave `site/repo/` free.

## D5. YAMS code allowed, LGPL kept in its own module

- **Date:** 2026-12-18
- **Decision:** code from YAMS (LGPL-3.0) may be used, but only in a separate Gradle module with
  attribution, never inside `starforge-lib`.
- **Why:** keeps the main library free of LGPL terms so a later public release can comply.
- **Consequences:** no YAMS-derived code exists yet. When it comes, add a module in
  `settings.gradle` with its own license notice.

## D6. Reuse community tools; build only the gaps

- **Date:** 2026-12-18
- **Decision:** use existing tools where they exist (flashpoint, wpilog-mcp, frc-mcap) and build only
  what is missing: `starforge fit`, `track` and `saveback` today; NIS and shot maps are planned.
- **Why:** less code to maintain.
- **Consequences:** before writing a new tool, check whether one of those already does it.

## D7. maple-sim pinned to 0.4.0-beta

- **Date:** 2026-12-18
- **Decision:** robots pin maple-sim 0.4.0-beta (the Orion robot's `vendordeps/maple-sim.json` says
  `0.4.0-beta`).
- **Why:** the newer published vendordep URL points at a jar that does not exist.
- **Consequences:** do not "update" maple-sim blindly. `RollerIOSim.setPieceSensorTripped` is the
  hook a maple-sim intake uses to report a piece.

## D8. Pigeon 2 primary, T265 backup, encoders last

- **Date:** 2026-12-18
- **Decision:** the robot's heading comes from a Pigeon 2 (or newer Pigeon), falling back to the
  T265, then to wheel encoders.
- **Why:** the team is getting a Pigeon 2; the T265 already works as a gyro on the swerve robot *(inferred: robot-side branch, not in this repo)*.
- **Consequences:** the robot nests two `FallbackHeading`s ([page 8](08-architecture.md#the-heading-chain)).
  The Pigeon and T265 sources are robot-side code.

## D9. One set of steer gains for robot and sim

- **Date:** 2026-12-18
- **Decision:** the swerve steer gains the real robot runs are the same ones its sim uses,
  converted from per rotation to per radian (the robot repo's `SteerGains.fromPhoenixPerRotation`).
- **Why:** when sim and robot use different gains, sim results say nothing about the robot.
- **Consequences:** never tune a sim-only gain. Starforge mechanisms follow the same rule: one
  `MechanismGains` feeds both `...IOTalonFX` and `...IOSim`.

## D10. Superstructure: undecided

- **Date:** 2026-12-18
- **Decision:** not made. The recommendation is our own state graph now, and WPILib Commands v3
  later when it is stable.
- **Why:** a state graph we own keeps elevator and wrist moves safe today; Commands v3 can replace
  it once it is stable *(inferred: Commands v3's status for 2026 was not checked)*.
- **Consequences:** Starforge has no superstructure code yet. See [page 16](16-open-questions.md).
  Replaced by D18.

## D11. The swerve drive lives in the library

- **Date:** 2026-12-18
- **Decision:** the swerve drive (`Drive`, modules, gyro IOs, odometry, maple-sim, driver commands,
  tuning tests, SysId, PathPlanner glue) is in `starforge-lib` under `swerve.*`, not in each robot.
- **Why:** every Orion robot is a swerve; one tested copy beats a copy per robot that drifts.
- **Consequences:** robots keep only `TunerConstants`, the gyro list, the motors, the mass and the
  field ([page 21](21-add-a-swerve-drive.md)). Log keys are fixed by the library.

## D12. Tuner X is read through one adapter

- **Date:** 2026-12-18
- **Decision:** `swerve.tuner.TunerSwerve` is the only class that reads a generated
  `TunerConstants`; it turns it into `DriveConfig`, module IOs, the Pigeon 2, the sim specs and the
  steer control.
- **Why:** regenerating `TunerConstants` in Tuner X must not ripple through the robot; any team's
  file plugs in with one constructor call.
- **Consequences:** every module is assumed built the same (the first module's gains and ratios
  stand for all). Tuner X does not say which motors are fitted or what the robot weighs, so the
  robot passes `DCMotor`s and the mass.

## D13. The vendordep only requires AdvantageKit, Phoenix 6 and WPILib commands

- **Date:** 2026-12-18
- **Decision:** `vendordeps/Starforge.json` `requires` lists only AdvantageKit, Phoenix 6 and the
  WPILib command library. maple-sim, PathPlannerLib and Studica are `compileOnly` and optional.
- **Why:** a robot without a NavX, PathPlanner or maple-sim sim should not have to install them.
- **Consequences:** classes that name those libraries (`swerve.sim`, `swerve.pathplanner`,
  `swerve.io.navx`, `simulation.gamepiece`) fail with `NoClassDefFoundError` at runtime if the
  robot uses them without the vendordep. Their `package-info.java` says which vendordep they need.

## D14. LEDs and rumble go through a priority arbiter

- **Date:** 2026-12-19
- **Decision:** subsystems never touch LEDs or rumble. They hold a `FeedbackRequest` for a state;
  `LedStatus` (per segment) and `RumbleStatus` (per controller) pick the highest-priority active
  request each loop. Device differences sit behind `LedIO` (AddressableLED, CANdle, Blinkin, Sim,
  None) and `RumbleOutput`.
- **Why:** with direct access the last writer wins by accident, and an error or brownout can be
  hidden by an intake color. One arbiter also gives one place to log what the drivers saw
  (`LEDs/<segment>/State`).
- **Consequences:** a new state is a new `LedState` with a priority, not a new `if`. Robot code
  adds a small `FeedbackSource` that maps mechanism state to requests
  ([page 23](23-add-leds-and-feedback.md)). Starforge's own patterns replace WPILib's
  `LEDPattern` so they run in plain JUnit without allocation; `WpilibLedPattern` adapts WPILib's
  when wanted.

## D15. Seed and check is the default for external encoders

- **Date:** 2026-12-19
- **Decision:** a roboRIO-wired encoder (duty-cycle, analog, potentiometer, a DIO switch) never
  becomes a Talon FX's feedback. The Talon keeps its rotor sensor and Motion Magic;
  `ExternalPositionSeed` sets its position at boot and when the mechanism is still and the two
  disagree, and raises a belt-skip alert when they disagree while moving.
  `PivotEncoder.externalAbsolute()` selects it. roboRIO-side control (`PivotIORioControl`) is the
  fallback only for a mechanism with no usable Talon-side sensor.
- **Why:** the Talon's loop runs at 1 kHz; a roboRIO sensor is read every 20 ms and arrives late, so
  closing the loop on it means 50 Hz control with softer gains. Seeding keeps the fast loop and still
  gets the absolute position and a skip check.
- **Consequences:** a skip while moving is detected but only corrected once the mechanism is still.
  A disconnected encoder never reseeds. Mechanisms take a `PositionSeed` strategy
  (`NoPositionSeed` by default). See [page 22](22-add-a-sensor.md).

## D16. Talon hardware limits with auto-set are preferred for end of travel

- **Date:** 2026-12-19
- **Decision:** an end-of-travel switch is wired to the Talon FX (its pin or a CANdi, CANcoder or
  CANrange source) and configured through `HardwareLimits`, with auto-set on the homing end. A
  roboRIO DIO switch with `LimitSwitchGuard` is only for switches the Talon cannot reach.
  Normally-closed switches are recommended.
- **Why:** the Talon cuts output in its own loop, about 20 ms sooner than any roboRIO code, and
  auto-set re-zeroes an elevator every time it reaches the bottom, so belt skips never accumulate
  and no homing command is needed. Normally closed fails safe on a cut wire.
- **Consequences:** sim mimics the switch (trigger position, hysteresis, auto-set) from the true
  position. `starforge health` flags a switch that never closed while the mechanism reached its end.

## D17. Vision and auto-align live in the library, as strategies

- **Date:** 2026-12-19
- **Decision:** the vision subsystem, its camera IOs (Limelight over NetworkTables, PhotonVision,
  two sims, none) and drive-to-pose / align assist move from the Orion and Manta robots into
  `vision` and `swerve.align`. Rejection is one class per rule, trust is a `StdDevModel`, and
  vision feeds the estimator through `VisionMeasurementSink`. PhotonLib is `compileOnly` at
  v2026.3.4, like the other vendors.
- **Why:** both robots carried identical copies of thirteen vision files and a PID drive-to-pose.
  Rules as strategies let a robot add or reorder one without touching the rest, and each logs its
  own reason. The sink keeps the pose estimator swappable for the better estimator planned later.
- **Consequences:** robots keep only camera configs, field poses and button bindings
  ([page 25](25-align-and-vision.md)). `VisionTrust` stays as a one-call adapter. The Limelight IO
  needs no vendor library; the PhotonVision classes need the photonlib vendordep. The 2027
  PhotonLib alpha is not taken.

## D18. Our own superstructure state graph now, Commands v3 later

- **Date:** 2026-12-19
- **Decision:** Starforge has its own superstructure: states, a state graph with precomputed
  shortest paths, per-edge joint order, safety rules, timeouts and homing
  (`superstructure/`, [page 24](24-add-a-superstructure.md)), built on the 2026 WPILib command
  library. It replaces D10. When WPILib Commands v3 is stable, only the thin command layer moves.
- **Why:** an elevator with a wrist on its carriage needs safe ordering now, for the 2027 season,
  and Commands v3 was not stable to build on *(inferred: its status was not checked)*. Keeping the
  logic in a plain class (`GraphFollower`) makes it testable without HAL and independent of the
  command library, so the later move costs only `Superstructure`, four commands and one trigger.
- **Consequences:** robots define states and edges as data instead of composing
  `MoveToHeight`/`MoveToAngle` groups; homing on first enable is part of the superstructure, so an
  auto no longer schedules its own homing. Mechanism commands must not drive the same mechanisms
  while the superstructure is in use.

## D19. Shared sim tooling lives in the library

- **Date:** 2026-12-19
- **Decision:** the scripted Driver Station, the replay comparison, the step-test and auto checks
  and the sim/replay runners are `starforge` subcommands (`ds`, `sim-run`, `replay-check`,
  `sim-check`) in `tools/`, numpy and the standard library only. A robot keeps
  `tools/starforge.sh` (finds the command through `STARFORGE_HOME`, default `../starforge`, or PATH),
  `tools/starforge-sim.toml` (plans, step-test names, auto criteria) and one-line wrappers. The day-1
  arena (`simulation.arena`) and `runtime.RobotMode` moved into the library with it.
- **Why:** Orion, Manta and the template each had a copy, and the copies drifted: the old Driver
  Station slept 20 ms after each send, so on a busy machine a late packet disabled the robot for a
  loop and restarted the auto. The template fixed it (10 ms on a fixed schedule, grade the longest
  auto run); Orion and Manta still had the bug. One copy fixes every robot at once, and an auto's
  checks become data instead of a script per robot. `ROBOT_SIM_MODE=REPLAY` is a contract between
  `replay-check` and the Java side, so `RobotMode` lives next to it.
- **Consequences:** the toml format and the CLI flags are an interface for every robot; change them
  compatibly or update all robots ([appendix C](19-appendix-cli-flags.md#starforge-simtoml)).
  Robots need Python 3.11+ and a Starforge checkout or install for their sim checks, and CI installs
  the command. Not moved, on purpose: each robot's `RobotHardware` interface and its
  Real/Sim/Replay implementations (they list the robot's own mechanisms, which is the wiring a
  reader needs to see), `TunerModules` (it names the robot's generated `TunerConstants`;
  `TunerSwerve` is already the library half), and the AdvantageKit receiver setup in `Robot`
  (it calls the `LoggedRobot`'s own `setUseTiming`, and it is where a student learns how logging
  starts).

## D20. Control logic uses replayed time; FPGA time only for measurements

- **Date:** 2026-12-19
- **Decision:** anything that decides what the robot does (superstructure edge timing, homing
  timeouts, the steer step, LED patterns, rumble pulses, alert re-reads) reads `ReplayedClock`,
  AdvantageKit's loop timestamp (`Logger.getTimestamp()`), injected through the constructor.
  `FpgaClock` (`RobotController.getFPGATime()`) is only for measurements that are never fed back
  into a decision: loop stage timing and the odometry thread's sample timestamps, which are logged
  as inputs. Other roboRIO reads that feed a decision (the battery, NetworkTables alert counts) are
  logged as inputs first (`RobotStatus/Battery`, `RobotStatus/Alerts`).
- **Why:** AdvantageKit replays inputs and its own timestamp, not the FPGA timer or the roboRIO.
  Manta's replay differed on `Superstructure/EdgeElapsedSeconds`, `Edge` and `Next` because the
  superstructure read `Timer.getFPGATimestamp()`, and its LEDs showed different LowBattery and
  Ready states because the battery was read directly. AdvantageKit 26 also points
  `RobotController.getTime()` at its timestamp (`Logger.start`), so WPILib `Timer` objects and
  `Timer.getTimestamp()` replay too; `Timer.getFPGATimestamp()` does not.
- **Consequences:** no library class reads `Timer.getFPGATimestamp()` for control. Convenience
  constructors default to `ReplayedClock`; tests inject `ManualClock` or `SteppedClock`.
  `SuperstructureReplayTest` and `RobotStatusReplayTest` run a log-then-replay and must stay equal.
  Robots drop their own `LoggedClock`, `LoggedBatteryMonitor` and `ReplayableSuperstructure`.

## D21. Operator selection is a logged input; the grid is data

- **Date:** 2026-12-19
- **Decision:** the operator's choice of target and piece reaches the robot as `@AutoLog` inputs
  (`OperatorSelectionIOInputs`: target id, piece id, a sequence number, connected), from any
  source behind `OperatorSelectionIO` (an NT4 app, a USB button box, a script in sim, nothing in
  replay). The scoring targets are a `TargetGrid` built in robot code (id, cell, pieces, blue
  scoring pose, superstructure state name) and sent to the app as JSON; the app draws whatever the
  robot sends. The app reaches the robot over USB: `adb reverse` on the Driver Station laptop and
  `starforge operator-relay` forwarding to the robot's NT4 server ([page 26](26-operator-input-and-apps.md)).
- **Why:** a selection decides where the robot drives and which state the superstructure goes to,
  so replay must see it as the robot did (D20's rule: anything that feeds a decision is logged
  first). Read straight from NetworkTables it would be missing in replay, and `AlignAndScoreSelected`
  would replay to a different node. A sequence number, not the target text, marks a new choice, so
  choosing the same node twice still counts and a stale value on reconnect does not. Keeping the
  grid in robot code means one source for poses, state names and the app's layout: a new season
  changes one builder, not the app, and the poses come from the same AprilTag layout the robot
  localizes with.
- **Consequences:** a robot builds its grid once and checks it against the state graph at startup
  (`StatesByName.requireEveryTargetState`). The app and the robot share the topic names
  (`OperatorTopics` on both sides) and the JSON `format` number; a breaking change bumps the format
  and the app refuses a grid it cannot read. The pad's use at events depends on each season's
  wireless and operator-console rules, so a button box (the same IO, logged the same way) stays
  the fallback.

## D22. REV Sparks are a second hardware vendor, in mechanism units, REVLib optional

- **Date:** 2026-12-19
- **Decision:** `hardware.rev` and `swerve.io.rev` add SPARK MAX / SPARK Flex IOs for the
  elevator, pivot, roller, flywheel and swerve module, built from the same config records as the
  Talon FX IOs. REVLib 2026.0.5 is `compileOnly`, like Phoenix, and stays out of the vendordep's
  `requires` (D13): a CTRE-only robot never installs it. The Spark's conversion factors make it
  count mechanism units (m, rad), so only kP (÷ nominal volts), kD (× 1000 ÷ nominal volts) and RPM
  need converting, and voltage compensation is always on. Feedforward runs on the Spark (REVLib
  2026's `FeedForwardConfig`) with MAXMotion for a trapezoid; an exponential profile, which MAXMotion
  lacks, runs on the roboRIO with the library's model feedforward as the arbitrary feedforward. The
  config mapping goes through the `SparkConfigTarget` adapter so it is tested without REVLib's
  native library. Spark odometry rides the existing `PhoenixOdometryThread` as generic signals.
- **Why:** teams that build a REV robot (or a past REV robot such as a 2023 one) can reuse every
  subsystem, command, sim and tool; only the IO line changes. Mechanism units on the device remove
  the per-rotation conversion that caused the CTRE drive-gain bugs. REVLib's config objects need the
  native library to flatten, so testing the values through an adapter is the only JNI-free way.
- **Consequences:** Talon-only features have no Spark form and are documented as such on
  [page 27](27-use-rev-motors.md): supply current limits, torque-current FOC, fused CANcoder,
  Motion Magic jerk and Expo, device timestamps (REVLib 2026 Spark frames have none, so samples are
  stamped at read time). `LimitSwitchSourceType.SPARK_DATA_PORT` and
  `PivotEncoderType.SPARK_ABSOLUTE` are Spark-only and the Talon IOs refuse them; the Spark IOs
  refuse CTRE remote sources. A Spark robot still needs Phoenix 6 installed for the odometry thread
  class, which the vendordep already requires. Nothing has run on a real Spark yet
  ([page 16](16-open-questions.md#rev-hardware)).

## D23. Aiming is a shot-map strategy plus an iterated virtual target, in the library

- **Date:** 2026-12-19
- **Decision:** the library owns aiming and shooting as strategies: a `ShotMap` (an allocation-free
  `InterpolatedShotMap` table, generated first by the physics `BallisticShotModel` and then fitted
  from logged shots with `starforge shotmap`), `ShootOnTheMove` that iterates a virtual target
  `T − v·t(d)` to convergence and feeds the heading rate forward, a `ReadyToShootGate` built from
  one `ReadyCheck` per blocker, and a `Turret` mechanism with cable-wrap goal selection and a
  field-relative aim. A robot with no turret aims the drive through `ShotHeadingTarget` and
  `AlignAssist`. The hood angle is the launch angle above the horizon.
- **Why:** every shooter game (2020, 2022, 2026) needs the same pieces, and teams that score on the
  move all converge on a table plus a virtual target. A table is what the robot really did; physics
  alone depends on the exit-speed factor and drag, which are the least certain numbers, so physics
  only seeds the table. Iterating instead of one correction keeps the virtual target consistent
  with the time of flight at its own distance; the sim test shows every in-range shot hitting up to
  3 m/s with drag. One check per blocker makes `Aiming/BlockedBy` say why the robot is not
  shooting, and a new rule is a new class, not a new branch.
- **Consequences:** `HeadingTarget` gained a default `headingRateRadPerSec` and `HeadingProfile` a
  moving goal, used by `AlignAssistController`; other targets keep 0. `TalonFXMotorGroup` gained a
  position-plus-velocity request (`PositionRequest`) for tracking. The superstructure keeps fixed
  goals per state; continuous aim is a joint that follows the live solution (the test example uses
  NaN as "follow"), not a new superstructure feature. `DragDrift` corrects for drag on
  the robot's share of the velocity (0.37 m to 0.12 m worst miss at 3 m/s in sim). The compensation assumes the velocity holds through
  the flight, so the gate limits robot speed and acceleration. Open items are on
  [page 16](16-open-questions.md#aim-and-shoot).

## D24. CAD to sim reads Onshape and writes constants, not configs

- **Date:** 2026-12-19
- **Decision:** `starforge cad` reads the robot's Onshape assembly over the REST API (HMAC-signed,
  keys only from `ONSHAPE_ACCESS_KEY` / `ONSHAPE_SECRET_KEY`) and writes one
  `<Name>CadConstants.java` of named physical constants per mechanism, an AdvantageScope robot
  folder, a report and `cad.json`. Mate names are mechanism names; revolute mates become pivots or
  turrets, chained slider mates an elevator, everything else rigid. Gear ratios come from
  `ratio_<mechanism>` configuration variables. What the CAD cannot know is an explicit `TODO_`
  constant. The Onshape source is a strategy (`OnshapeApi`: live, offline, recording) so a run can
  be saved once and replayed with no keys.
- **Why:** the numbers the sim needs most (moving mass, center of mass, inertia about the joint,
  travel) are already in the CAD, and copying them by hand drifts. Constants instead of full config
  records keep each robot's wiring, gains and choices in its own code, so a CAD change never
  rewrites a config; `--diff` shows what moved. Onshape is the team's CAD and the only one with an
  open REST API for mates and mass properties. Saved responses make the tool testable without keys
  and let a run be reviewed offline.
- **Consequences:** only Onshape; other CAD tools need an import into Onshape. CAD mass is a
  starting point: real mass and friction come from `twin` and SysId. Closed loops, flexible
  sub-assemblies and linkages are not modelled. Until a real document has been read, the glTF
  frame, the translation request fields and the mate limit parameter names are unproven
  ([page 16](16-open-questions.md#cad-to-sim)).

## D25. Build on the 2027 beta now, with late vendors switched off

- **Date:** 2026-12-23
- **Decision:** the library moves to WPILib 2027.1-1.0-beta before kickoff. Code for a vendor without
  a beta release stays in the repo and is left out of the build by `starforgeVendors`. maple-sim's
  season-free core is ported into `maple-sim/`, and AdvantageKit is built from its `main` branch.
- **Why:** the season runs on Systemcore, and the field frame, clock units and swerve math changed in
  ways that compile and misbehave. Those are cheaper to find now than in build week. Waiting for every
  vendor would leave no time to find them.
- **Consequences:** REV, PathPlanner, PhotonVision and navX code is not compiled or tested on 2027 yet.
  The ported maple-sim must be dropped when upstream releases one. A robot still on 2026 stays on
  Starforge 0.9.

## D26. One class knows which way the driver faces

- **Date:** 2026-12-23
- **Decision:** `field.DriverPerspective` turns the alliance into the driver's forward heading. The
  joystick, snap-to-angle, heading reset and align commands all ask it.
- **Why:** the four of them each had their own copy of "red is flipped", and in 2027 the flipped
  alliance is blue. A missed copy would drive the robot backward on one alliance only.
- **Consequences:** another change of field frame is one edit and one test.

## D27. Our own pose estimator, a Kalman filter that knows what the robot just did

- **Date:** 2026-12-23
- **Decision:** `SwerveOdometry` no longer uses WPILib's `SwerveDrivePoseEstimator`. `PoseUncertainty`
  grows with distance driven, angle turned and wheel slip, and shrinks with every vision pose; that
  sets how much the next pose counts. A pose more than 5σ away is ignored, and each one ignored makes
  the robot doubt itself more, so a camera that keeps insisting wins.
- **Why:** WPILib's default trusts a gyro to 0.1 rad, so one frame of a tag 2.5 m away moves the heading
  by a fifth of its error. In the template's sim a parked robot's heading wandered by degrees. WPILib also
  throws away newer vision when an older frame arrives late, which happens with two different cameras.
- **Consequences:** in the template's auto the pose error while moving fell from 5.6 cm and 3.0° to 1.0 cm
  and 0.6°. `PoseEstimateComparisonTest` keeps it ahead of WPILib's default in eight kinds of driving.
  The drift numbers are estimates until a robot day
  ([page 16](16-open-questions.md#vision-and-align)).

## D28. The drive limits its own acceleration, behind a strategy

- **Date:** 2026-12-23
- **Decision:** `Drive.runVelocity` passes every request through a `SetpointPlanner`. The template uses
  `GripLimitedSetpoints`; the default, `ImmediateSetpoints`, behaves as before. The planner also returns the
  acceleration, which the module IOs send as drive kA feedforward.
- **Why:** only some commands limited acceleration, each in its own way. A limit inside the drive covers
  autos, aligning and snap-to-angle too, and only that place knows the acceleration kA needs.
- **Consequences:** `ModuleIO.setDriveVelocity` takes an acceleration. Friction and drive kA are now
  numbers worth measuring. The REV version is written but not compiled until REVLib has a 2027 release.

## D29. A small path follower of our own

- **Date:** 2026-12-23
- **Decision:** `swerve.path` drives curves built from points in code, on WPILib's spline generator with a
  friction-circle constraint.
- **Why:** no path library has a WPILib 2027 release, and an auto that only drives straight lines is slow.
  The generator is already in WPILib and the limits already exist, so the new part is small.
- **Consequences:** no editor and no replanning around obstacles. PathPlanner stays the choice once it is out.

## D30. Feedforward is fitted from averages, not from a smoothed acceleration

- **Date:** 2026-12-23
- **Decision:** when a log has position and velocity, `starforge fit` averages the motor equation over 8 loops
  at the robot's own loop times. `MechanismVoltageTest` makes such logs for any mechanism.
- **Why:** averaged over any stretch of time the equation is exact, so nothing has to be differentiated or
  smoothed. A smoothed acceleration misses a mechanism that gets to speed within a loop or two, and reported a
  kA 38 times too small with a small error bar. Eight loops divide the sensor noise; more gained little in tests
  with noise. An even time grid was tried and dropped: loops run a little early or late, and a held value then
  sometimes puts two loops of motion into one step.
- **Consequences:** a stretch with a standstill in it is thrown away, since friction at rest is not kS. Logs with
  only one of the two signals still use the derivative.

## D31. Brownouts are prevented in the motor controller

- **Date:** 2026-12-23
- **Decision:** the template's drive motors have a 40 A supply current limit, and the sim obeys the same number
  (`SupplyCurrentLimit`). The sim's battery can be swapped for a worn one, and reacts within one loop.
- **Why:** two other ideas were built, measured on a worn battery and removed. Easing off when the measured
  voltage falls comes too late: the dip is over within 0.1 s. Limiting the power of the planned acceleration
  misses it too, because the wheels lag the plan at a launch and the motors pull harder than planned. Neither
  raised the lowest voltage in the sim.
- **Consequences:** a fresh battery loses about 3 % of the distance driven in hard reversals. Regenerating the
  file with Tuner X drops the limit, so check it afterwards.

## D32. Each autonomous in sim starts from the starting line

- **Date:** 2026-12-25
- **Decision:** when autonomous starts, the robots call `SimulatedField.resetForAuto`: the simulated robot goes
  back to its start pose and the game pieces to their places. Manta also gets its preloaded coral again.
- **Why:** an auto resets odometry to its start pose. The first auto of a sim session matched the body; a second
  one began meters away from it, and vision then pulled the estimate back while the auto drove. On screen the
  robot jumped and looked slow, though the loops took under 2 ms.
- **Consequences:** driving somewhere in teleop and then starting an auto moves the simulated robot to the start.
  Real robots and replay do nothing here.
