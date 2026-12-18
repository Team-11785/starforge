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
  Replaced by D17.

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

## D17. Our own superstructure state graph now, Commands v3 later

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
