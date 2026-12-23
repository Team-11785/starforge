# 28. Aim and shoot

A shooter that scores from anywhere in range, standing still or driving: a turret that turns
past a full circle inside its cable wrap, a shot map from distance to flywheel speed, hood angle and
time of flight, shoot-on-the-move that aims at a virtual target, and a gate that says when a shot
will go in. Library paths are relative to `starforge-lib/src/main/java/org/team11785/starforge/`.
Why it is built this way is decision D23 on [page 12](12-decisions.md). Everything here runs in sim
and JUnit; none of it has run on a real shooter yet ([page 16](16-open-questions.md#aim-and-shoot)).

| Package | What |
| --- | --- |
| `mechanism.turret` | `Turret` (subsystem), `TurretConfig`, `TurretGoalSelector`, `TurretFrame`, `TurretAimPlanner` |
| `mechanism.turret.io` | `TurretIO`, `TurretIOInputs` (`@AutoLog`), `TurretIOTalonFX`, `TurretIOSim`, `TurretIONone` |
| `aiming` | `ShotMap`, `InterpolatedShotMap`, `ShotSolution`, `ShotTarget`, `ShootOnTheMove`, `MovingShotSolution`, `ShotAimer`, `AimingRecorder`, `PieceDrift` (`UndampedDrift`, `DragDrift`) |
| `aiming.ballistic` | `BallisticShotModel`, `LaunchGeometry`, `DragModel`, `ProjectileFlight`, `HoodSchedule` (`FixedHoodAngle`, `LinearHoodSchedule`) |
| `aiming.ready` | `ReadyToShootGate`, one `ReadyCheck` per `ShotBlocker`, `ReadyGateSettings`, `StandardReadyChecks` |
| `aiming.adapter` | `TurretShotAim`, `ShotHeadingTarget` (no turret), `ShooterSpinUp`, `TurretShotMeasurements`, `DriveShotMeasurements` |
| `aiming.shotlog` | `ShotRecorder`, `ShotOutcome`, `ShotLog` (`AdvantageKitShotLog`): writes every shot to the log for `starforge shotmap` |
| `aiming.sim` | `ShotExitPose`, `SimShotLauncher` (fires a held piece through `PieceLauncher`) |

## One loop of aiming

```mermaid
flowchart LR
  POSE[Drive pose + field speeds] --> SOTM[ShootOnTheMove]
  MAP[(ShotMap)] --> SOTM
  SOTM --> SOL[MovingShotSolution]
  SOL --> TUR[TurretShotAim: turret.aimFieldRelative]
  SOL --> DRV[ShotHeadingTarget: AlignAssist turns the drive]
  SOL --> SPIN[ShooterSpinUp: flywheel + hood goals]
  SOL --> COND[ShotConditions]
  MEAS[ShotMeasurements: flywheel, hood, aim now] --> COND
  COND --> GATE{ReadyToShootGate}
  GATE -- first failing check --> BLK[Aiming/BlockedBy]
  GATE -- all pass, debounced --> READY[Aiming/Ready: feed the piece]
```

`ShotAimer` is the facade: one `update(pose, fieldSpeeds, dt)` per loop solves the shot, fills the
conditions, updates the gate and records everything. The robot sends `aimer.solution()` to its
mechanisms and runs the feeder only while `aimer.ready()`.

## The turret

A turret is a rotary joint with no gravity load whose travel is limited by the cables that run
through it, not by a full circle. `TurretConfig.cableWrap` is a `SoftLimits` that may span more
than 2π (the test turret has ±270°). Angles are radians, counter-clockwise seen from above, 0 where
the turret points along `mountYawRadians` on the robot.

**Goal selection.** The same direction is reachable at every goal + 2πk inside the wrap.
`TurretGoalSelector.select` takes the one nearest to where the turret is: the short way across ±π
when it fits, the long way (an unwind) when the short way would cross a limit. A wrap shorter than
2π has a dead zone; a goal there goes to the nearer end and `lastGoalReachable()` is false
(`TurretGoalSelectorTest`).

**Field-relative aim.** `Turret.aimFieldRelative(fieldAngle, fieldRate, robotHeading, robotOmega)`
subtracts the heading (and the mount yaw) to get the turret angle, and feeds `fieldRate − robotOmega`
forward: to keep pointing the same way while the robot spins at ω, the turret must turn at −ω.
`TurretAimPlanner` decides how to get there:

- goal within `trackingWindowRadians`: **track** with `TurretIO.trackAngle(angle, velocity)`, a
  position loop with the velocity as feedforward (PositionVoltage with its Velocity field on a Talon
  FX, `TalonFXMotorGroup.runPosition`);
- farther (a new target, an unwind): a **profiled move** with Motion Magic (`runToAngle`);
- in the dead zone: no feedforward.

`TurretIOSimTest.holdsAFieldDirectionWhileTheRobotSpins` spins the robot at 2 rad/s and keeps the
field error under 1.5°; without the feedforward the error is more than twice as large.

**Step test.** `Turret` implements `StepTestable`, so `MechanismStepTest` steps it on a robot like
any other mechanism ([page 4](04-tune-a-mechanism.md)). In JUnit,
`TurretIOSimTest.ninetyDegreeStepPassesTheStepTest` grades a 90° step with `StepResponseTracker`.

**Encoder.** The Talon closes its loop on the rotor sensor, seeded with `startingAngleRadians` at
boot. For an absolute check, pass an `ExternalPositionSeed` to the `Turret` constructor (seed and
check, D15). A single absolute encoder cannot tell the turns of a wrap wider than 2π apart; see
[page 16](16-open-questions.md#aim-and-shoot).

```java
static final double TURRET_INERTIA_KG_METERS_SQUARED = 0.15;
static final double WRAP_RADIANS = Math.toRadians(270);
static final double START_ANGLE_RADIANS = 0.0;
static final double AT_GOAL_TOLERANCE_RADIANS = Math.toRadians(1.0);
static final double TRACKING_WINDOW_RADIANS = Math.toRadians(20.0);
static final double ZERO_IS_ROBOT_FORWARD_RADIANS = 0.0;

TurretConfig turretConfig =
    new TurretConfig(
        "Turret",
        new MotorGroupConfig(CanMotorIds.single("can_s0", 30), gearbox, false, true, limits),
        TURRET_INERTIA_KG_METERS_SQUARED,
        new SoftLimits(-WRAP_RADIANS, WRAP_RADIANS),
        START_ANGLE_RADIANS,
        AT_GOAL_TOLERANCE_RADIANS,
        TRACKING_WINDOW_RADIANS,
        ZERO_IS_ROBOT_FORWARD_RADIANS,
        FeedforwardFromModel.flywheel(gearbox, TURRET_INERTIA_KG_METERS_SQUARED)
            .withFeedback(60.0, 2.0, 0.0),
        new MotionConstraints(10.0, 60.0, 0.0, ProfileShape.TRAPEZOID));
Turret turret = new Turret(turretConfig, new TurretIOTalonFX(turretConfig, phoenix));
```

(The `//` notes are for this page only; robot code names them as constants.)

## The shot: a map or physics

A `ShotMap` answers three questions for a distance: flywheel speed (rad/s at the output), hood angle
(the launch angle above the horizon, which is the hood pivot's goal) and time of flight. Lookups
take and return `double`s, so the loop allocates nothing.

| | `InterpolatedShotMap` | `BallisticShotModel` |
| --- | --- | --- |
| What | a table of `ShotSolution` rows, linear between rows, held at the ends | gravity plus optional quadratic drag, flown with `ProjectileFlight` (midpoint method, 1 ms) |
| Where the numbers come from | logged shots, through `starforge shotmap` | `LaunchGeometry` (exit and target heights, exit speed per flywheel speed), `DragModel`, a `HoodSchedule` |
| In the loop | yes (array lookup, binary search) | no: a solve flies the piece about 60 times; use `generateMap` once at startup |
| Trust | what the robot really did | only as good as the exit-speed factor and drag guess |

The physics model is for the first day: build a map from it, shoot, then replace it with a fitted
one. At a fixed launch angle the height a piece has when it reaches the target's distance only grows
with exit speed, so `solve` finds the speed by bisection and refuses a hood so flat the piece would
still be rising at the target. `BallisticShotModelTest.matchesTheVacuumFormula` checks it against
v² = g d² / (2 cos²θ (d tanθ − Δh)).

The test shooter (`HubShooter`, a 2026-style hub, 1.83 m high, 0.5 m radius; a 15 cm, 215 g ball;
hood 70° at 1.5 m down to 50° at 6 m) generates this map with drag:

| distance m | flywheel rad/s | hood ° | time of flight s |
| --- | --- | --- | --- |
| 1.5 | 234.8 | 70.0 | 0.761 |
| 2.5 | 267.2 | 65.6 | 0.934 |
| 3.5 | 294.7 | 61.1 | 1.028 |
| 4.5 | 320.2 | 56.7 | 1.082 |
| 6.0 | 358.9 | 50.0 | 1.118 |

## Shoot on the move

A piece leaves with the launcher's own velocity v, so during its flight time t it drifts by v·t.
Aim instead at the **virtual target**

    V = T − v · t(|V − L|)

where T is the real target and L the launcher. t depends on the distance to V, so V is found by
iteration: start at V₀ = T, then V₍ₙ₊₁₎ = T − v · t(|Vₙ − L|), until it moves less than
`VirtualTargetSettings.convergenceMeters` (1 mm, at most 10 iterations). It converges because
|v| · dt/dd stays under 1 (at most about 0.15 s/m × 3 m/s = 0.45 here). The launcher's velocity includes ω × r
when the turret axis is off the robot's center. Then:

- **heading**: atan2 of V − L (field-relative; the turret or the drive turns to it);
- **flywheel speed and hood**: the map at |V − L|;
- **heading rate (feedforward)**: d/dt atan2(dy, dx). The line of sight shrinks at −v and the
  virtual target drifts because t changes with d, so with û the unit line of sight, t′ = dt/dd from
  the map and ḋ = −(û·v) / (1 + t′ (û·v)), the rate is (dy·vx − dx·vy)(1 + t′ ḋ) / d².
  `ShootOnTheMoveTest.theHeadingRateMatchesHowTheAimTurnsAsTheRobotDrives` checks it against a
  finite difference.

### Worked example

Launcher at (1.0, 4.0) m, target at (4.6, 4.0) m: 3.6 m straight ahead. The robot strafes at
v = (0, 2.0) m/s.

| iteration | distance m | t s | virtual target | moved m |
| --- | --- | --- | --- | --- |
| 1 | 3.6000 | 1.0349 | (4.600, 1.930) | 2.070 |
| 2 | 4.1526 | 1.0667 | (4.600, 1.867) | 0.064 |
| 3 | 4.1847 | 1.0683 | (4.600, 1.863) | 0.003 |
| 4 | 4.1863 | 1.0684 | (4.600, 1.863) | 0.0002, converged |

The shot: heading −30.7° (aim 2.14 m to the right of the hub, against the strafe), distance
4.19 m, flywheel 312.3 rad/s, hood 58.1°, time of flight 1.068 s, heading rate −0.433 rad/s. In
1.068 s the robot's 2 m/s carries the piece 2.14 m left, into the hub.

### With a turret, or without

- **Turret:** `TurretShotAim.aim(solution, pose, fieldSpeeds)` calls `turret.aimFieldRelative`
  with the solution's heading and heading rate and the robot's heading and ω.
- **No turret:** give `AlignAssistController` a `ShotHeadingTarget(solution, shooterYawOnRobot)`
  instead of `AimAtPoint`. The driver translates; the drive turns to the shot heading.
  `HeadingTarget.headingRateRadPerSec` (default 0) carries the heading rate, and `HeadingProfile`
  now aims its profile at a goal that moves at that rate instead of one that stops, so the drive
  does not lag a moving aim. `DriveShotMeasurements` reads the robot heading back as the aim.

### Sim results

`ShootOnTheMoveSimTest` fires from a turret 0.18 m off center at four distances and four robot
speeds; each cell is eight drive directions, each with and without a 1.5 rad/s spin (16 shots). The
turret is set exactly to the solution, the piece leaves through `LaunchKinematics.start` and flies
with drag in plain Java (`ShotLanding`), and the landing is where it comes down through the hub's
height. A shot whose virtual target falls outside the 1.5-6 m map is one the gate refuses
(`OUT_OF_RANGE`) and is counted apart. Hits / shots in range (worst miss, out of range):

| distance | still | 1 m/s | 2 m/s | 3 m/s |
| --- | --- | --- | --- | --- |
| 2 m | 16/16 (0.01 m) | 12/12 (0.09 m, 4 out) | 12/12 (0.21 m, 4 out) | 12/12 (0.37 m, 4 out) |
| 3 m | 16/16 (0.02 m) | 16/16 (0.12 m) | 16/16 (0.27 m) | 8/8 (0.34 m, 8 out) |
| 4 m | 16/16 (0.02 m) | 16/16 (0.16 m) | 12/12 (0.24 m, 4 out) | 8/8 (0.23 m, 8 out) |
| 5 m | 16/16 (0.03 m) | 12/12 (0.14 m, 4 out) | 8/8 (0.23 m, 8 out) | 8/8 (0.30 m, 8 out) |

Every in-range shot hits. Without drag the worst miss is under 0.005 m, so the residual is drag:
it slows the robot's share of the piece's velocity too, which a velocity × time correction does not
model (about 0.1 m of miss per m/s).

### Correcting for drag

The push a piece gets from the robot fades in the air. If it loses a share c of it every second, a flight of t
seconds drifts for s = (1 − e^(−c·t)) / c seconds instead of t, so the virtual target is T − v · s. That is the
`PieceDrift` strategy, the solver's last argument:

```java
static final double TYPICAL_PIECE_SPEED_METERS_PER_SEC = 7.0;

PieceDrift drift = DragDrift.from(ballDrag, TYPICAL_PIECE_SPEED_METERS_PER_SEC);
ShootOnTheMove solver =
    new ShootOnTheMove(map, hub, turretOnRobot, VirtualTargetSettings.DEFAULT, drift);
```

The same shots, worst miss with `DragDrift` (0.17 per second here); every in-range shot still hits:

| distance | still | 1 m/s | 2 m/s | 3 m/s |
| --- | --- | --- | --- | --- |
| 2 m | 0.01 m | 0.03 m | 0.06 m | 0.09 m |
| 3 m | 0.01 m | 0.03 m | 0.06 m | 0.12 m |
| 4 m | 0.01 m | 0.05 m | 0.11 m | 0.11 m |
| 5 m | 0.01 m | 0.07 m | 0.09 m | 0.12 m |

What is left comes from using one c for pushes along and across the flight; along it, drag takes about twice as
much. On the robot, shoot while driving steadily sideways: raise c if the pieces land against the drive
direction, lower it if they land with it. Without a `PieceDrift` the solver keeps the whole push (`UndampedDrift`).

### Without any correction

Aiming at the real target instead hits every still shot and
none at 1 m/s or faster (worst miss 1.0-3.3 m).

## The ready gate

`ReadyToShootGate` runs its `ReadyCheck`s in order and reports the first that fails as
`Aiming/BlockedBy`; when all pass it waits `debounceSeconds` (`SETTLING`) and then opens
(`Aiming/Ready`). `StandardReadyChecks` gives the usual order, cheapest first:

| Check | Blocker | Passes when |
| --- | --- | --- |
| `InShotRange` | `OUT_OF_RANGE` | the virtual distance is inside the map |
| `RobotSlowEnough` | `ROBOT_SPEED` | robot speed ≤ the limit the compensation was checked to |
| `RobotSteadyEnough` | `ROBOT_ACCELERATION` | \|Δv\|/dt ≤ the limit (the compensation assumes v holds) |
| `FlywheelAtSpeed` | `FLYWHEEL` | \|speed − goal\| ≤ tolerance |
| `HoodAtAngle` | `HOOD` | \|angle − goal\| ≤ tolerance |
| `AimOnTarget` | `AIM` | \|aim − heading\| ≤ max(minimum, atan(r·f / d)) |

The aim tolerance is the target's angular size: a 0.5 m radius at 2 m allows 14.0° with all of the
radius (f = 1) and 7.1° with half; at 5 m with half, 2.9°. Far shots must be aimed tighter, close ones need
not wait for a tolerance the turret cannot hold. `ReadyToShootGateTest` covers each blocker and the
debounce.

```java
static final double FLYWHEEL_TOLERANCE_RAD_PER_SEC = 8.0;
static final double HOOD_TOLERANCE_RADIANS = Math.toRadians(1.0);
static final double TARGET_RADIUS_FRACTION = 0.5;
static final double AIM_TOLERANCE_FLOOR_RADIANS = Math.toRadians(0.5);
static final double MAX_ROBOT_SPEED_METERS_PER_SEC = 3.0;
static final double MAX_ROBOT_ACCEL_METERS_PER_SEC_SQ = 4.0;
static final double DEBOUNCE_SECONDS = 0.1;

ReadyGateSettings gate =
    new ReadyGateSettings(
        FLYWHEEL_TOLERANCE_RAD_PER_SEC,
        HOOD_TOLERANCE_RADIANS,
        TARGET_RADIUS_FRACTION,
        AIM_TOLERANCE_FLOOR_RADIANS,
        MAX_ROBOT_SPEED_METERS_PER_SEC,
        MAX_ROBOT_ACCEL_METERS_PER_SEC_SQ,
        DEBOUNCE_SECONDS);
ShootOnTheMove solver =
    new ShootOnTheMove(map, hub, turretOnRobot, VirtualTargetSettings.DEFAULT);
ShotAimer aimer =
    ShotAimer.standard(solver, gate, new TurretShotMeasurements(turret, flywheel, hood));
```

## A shooting state in the superstructure

The superstructure of [page 24](24-add-a-superstructure.md) holds fixed goals per state. For
continuous aim, the example in the tests (`TurretShooterSuperstructure`, test code, not robot API)
gives its turret, hood and flywheel joints a `SHOOTING` state whose goals are
`FOLLOW_THE_SHOT` (NaN). A joint told to follow takes its goal from the live solution every loop
(`ShotFollower.follow`); the graph still decides when it is allowed to move and when it has
arrived. `TurretShooterSuperstructureTest` strafes at (0.4, 1.2) m/s while spinning at 0.6 rad/s
3.5 m from the hub: the gate first reports `FLYWHEEL`, opens after 24 loops, and the shot taken
from the measured turret, hood and flywheel lands 0.06 m from the center. Each loop:

```java
aimer.update(pose, fieldSpeeds, 0.02);
for (ShotFollower joint : followers) {
  joint.follow(aimer.solution(), pose, fieldSpeeds);
}
follower.update(now);
feeder.setRunning(follower.isAt(shooting) && aimer.ready());
```

## Tuning workflow with `starforge shotmap`

1. **Start from physics.** Measure the exit and target heights, guess the exit speed factor (wheel
   radius × about 0.5), pick a `HoodSchedule`, and `generateMap` with a `DragModel.ball`.
2. **Log shots.** Wire a `ShotRecorder` (below) and shoot; someone watching presses a button for hit or miss.
   `starforge shotmap practice.wpilogxz` reads them straight from the log. To give landings instead (a tape mark,
   or video), write the shots out with `--csv shots.csv`, fill in `landing` and maybe `tof`, and fit that file.
   Shots taken while driving are left out, because the moving-shot correction may be what missed.
3. **Fit.** `starforge shotmap shots.csv --exit-speed-per-flywheel 0.0254 --java` bins the shots
   by distance (`--bin`, 0.25 m) and fits one row per bin:
   - with `landing`: fits landing = a + b·speed over the bin and solves for the speed that lands at
     the bin's distance; with a single speed it scales by √(distance / landing);
   - with `hit` only: the middle of the scoring speeds and the mean scoring angle, so shoot a spread
     of speeds at each distance;
   - time of flight: the `tof` column's mean, else a vacuum estimate from the exit speed factor.
4. **Paste** the printed `new InterpolatedShotMap(List.of(new ShotSolution(...), ...))` into the
   robot's constants and shoot again. Bins with too few shots (`--min-shots`, 2) or no hits are
   listed as skipped.
5. **Then the moving shot.** Check the time-of-flight column with video; shoot-on-the-move is only
   as good as t(d). Raise `maxRobotSpeedMetersPerSec` only as far as moving shots keep scoring.

Flags are in [appendix C](19-appendix-cli-flags.md#starforge-shotmap-shots).

### Recording shots

```java
static final double CONTACT_TO_SENSOR_SECONDS = 0.06;
static final double LOOP_SECONDS = 0.02;

ShotRecorder shots =
    new ShotRecorder(new AdvantageKitShotLog(), CONTACT_TO_SENSOR_SECONDS, LOOP_SECONDS);

aimer.update(pose, fieldSpeeds, LOOP_SECONDS);
shots.update(aimer.conditions());
```

Call `shots.fired()` once when the exit sensor sees a piece leave, and `shots.mark(ShotOutcome.HIT)` or `MISS` from
two buttons. A mark belongs to the newest shot, and marking again corrects it. The flywheel slows down as the piece
goes through it, before the sensor sees it, so the recorder logs the speed from `CONTACT_TO_SENSOR_SECONDS`
earlier; logging the dipped speed would make the whole map too slow.

## Logged keys

`Aiming/Solution/*`, `Aiming/Shot/*`, `Aiming/VirtualTarget/{XMeters,YMeters}`, `Aiming/Ready`, `Aiming/BlockedBy`,
`Aiming/Conditions/*` and the turret's keys are in [appendix B](18-appendix-logged-keys.md#aiming-shotaimer).
In AdvantageScope plot `Aiming/Conditions/AimErrorRadians` against `AimToleranceRadians` and show
`Aiming/BlockedBy` as a string track: it says why the robot is not shooting.

## Needs hardware

- The exit speed per flywheel speed and the drag of the real piece: the physics map is a guess.
- The turret gains, tracking window and the Talon's PositionVoltage-with-Velocity on a real turret.
- The time of flight of real shots and how fast drag eats the robot's push, which shoot-on-the-move depends on.
- The robot speed and acceleration limits at which moving shots still score.
