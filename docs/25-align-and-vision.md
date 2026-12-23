# 25. Align and vision

AprilTag vision that feeds the swerve pose estimator, and auto-align that drives the robot to a
pose. Both are in the library, so a robot keeps only its cameras, its field poses and its button
bindings. Everything on this page runs in sim and in JUnit; none of it has run on a real robot yet
([page 16](16-open-questions.md#vision-and-align)).

| Package | What |
| --- | --- |
| `vision` | `Vision` (the subsystem), `VisionFactory`, `CameraConfig`, `CameraSetup`, `LatencyCompensation`, `VisionMeasurementSink` |
| `vision.io` | `VisionIO`, `VisionIOInputs` (`@AutoLog`), `VisionIONone` (replay) |
| `vision.limelight` | `VisionIOLimelight` (WPILib's driver, no vendor library), `LimelightObservations` |
| `vision.photon` | `VisionIOPhotonVision`, `VisionIOPhotonVisionSim` (need the photonlib vendordep) |
| `vision.sim` | `VisionIOTagSim`: a native-free simulated camera for tests |
| `vision.reject` | one `RejectionRule` per reason, `RejectionPipeline`, `StandardRejectionRules` |
| `vision.trust` | `StdDevModel` (`DistanceSquaredStdDevModel`), `MeasurementUse`, `VisionStdDevs` |
| `vision.pipeline` | `VisionPipeline` (reject, weigh, restrict), `CameraProcessor` |
| `swerve.vision` | `DriveVisionAdapter`: the drive as vision's estimator, heading and yaw rate |
| `swerve.align` | `DriveToPoseController`, `AlignAssistController`, goals, constraints, profiles |
| `swerve.align.command` | `DriveToPose`, `AlignAssist`, `AlignLog` |
| `field` | `FieldSymmetry` (rotational, mirrored), `AllianceSource` |

## One loop of vision

```mermaid
flowchart LR
  IO[VisionIO.updateInputs] --> LOG[Logger.processInputs Vision/name]
  LOG --> LAT[LatencyCompensation]
  LAT --> REJ{RejectionPipeline}
  REJ -- reason --> RLOG[Rejected + RejectReason]
  REJ -- NONE --> STD[StdDevModel]
  STD --> USE[MeasurementUse]
  USE --> EST[VisionMeasurementSink: the pose estimator]
  USE --> ALOG[Accepted + StdDevs]
```

Only logged inputs reach the rules, and the clock is AdvantageKit's (`LoggerVisionClock`), so log
replay makes the same accept/reject decisions the robot made.

## Camera setup

### Limelight

1. In the Limelight web UI set the camera's name (it is the NetworkTables table name), its pose on
   the robot (*robot space*), and an AprilTag pipeline with the season's field map.
2. Turn on MegaTag2. `VisionIOLimelight` reads every frame since the last loop through WPILib's
   built-in driver (`org.wpilib.drivers.vision.limelight.Limelight`), takes both the MegaTag1 and
   the MegaTag2 pose from it, and sends the robot heading every loop.
3. The robot needs no vendor library: `new VisionIOLimelight(new Limelight("limelight-front",
   robotToCamera), yawSource)`. A USB camera plugged into Systemcore uses the same driver.

The capture time is when the frame arrived minus the camera's capture and targeting latency. Poses
use the field center as the origin (`LimelightObservations`).

### PhotonVision

1. Name the camera in the PhotonVision UI and calibrate it at the resolution you will run.
2. Turn on multi-tag in the AprilTag pipeline and upload the season's field layout. With two or
   more tags the coprocessor's multi-tag solve is used; with one tag the robot solves it from the
   tag's field pose.
3. Measure `robotToCamera`: from the robot center on the floor to the lens, x forward, y left, z
   up, then the camera's roll, pitch and yaw. This is the `Transform3d` in `CameraConfig`.
4. Add the photonlib vendordep. No release for the 2027 beta was out on 2026-12-23, so this code is
   switched off until there is one ([page 31](31-wpilib-2027.md#vendors)).

PhotonVision timestamps are already capture times in WPILib-time seconds.

### Sim and replay

| Mode | `VisionIO` |
| --- | --- |
| Real | `VisionIOLimelight` or `VisionIOPhotonVision` |
| Sim (full) | `VisionIOPhotonVisionSim`: PhotonVision renders the tags from the maple-sim true pose (`SimulatedField.truePose()`) |
| Sim (light) / tests | `VisionIOTagSim`: tags in the field of view and facing the camera, pose with Gaussian noise ∝ d²/n; seeded `Random` |
| Replay | `VisionIONone` |

### Wiring

```java
DriveVisionAdapter driveAdapter = new DriveVisionAdapter(drive);
VisionClock clock = new LoggerVisionClock();
VisionPipeline pipeline = VisionFactory.standardPipeline(fieldLayout, driveAdapter, clock);
CameraConfig front =
    new CameraConfig("limelight-front", ROBOT_TO_FRONT_CAMERA, 1.0, EXTRA_LATENCY_SECONDS);
Vision vision =
    VisionFactory.create(
        List.of(new CameraSetup(front, hardware.createVisionIO(front, driveAdapter), pipeline)),
        fieldLayout,
        driveAdapter,
        clock);
```

`DriveVisionAdapter` is the drive's pose estimator (`VisionMeasurementSink`), its heading
(`RobotYawSource`, for MegaTag2) and its turn rate (`YawRateSource`, for the yaw-rate rule).
`SwerveOdometry` also implements `VisionMeasurementSink`, so another estimator only has to
implement that one method.

## Rejection rules

`StandardRejectionRules.all` runs the rules in this order; the first one that fails names the
logged `RejectReason`. Limits come from `RejectionLimits.defaults()`.

| Order | Rule | Rejects when | Default | Reason |
| --- | --- | --- | --- | --- |
| 1 | `NoTagsRule` | `tagCount ≤ 0` | | `NO_TAGS` |
| 2 | `StaleRule` | `now − t > maxAge` | 0.5 s (the estimator keeps 1.5 s) | `STALE` |
| 3 | `AmbiguityRule` | `tagCount = 1` and `ambiguity > max` | 0.3 | `AMBIGUOUS` |
| 4 | `HeightRule` | `|z| > max` | 0.75 m | `OFF_THE_FLOOR` |
| 5 | `FieldBoundsRule` | `x ∉ [−m, L + m]` or `y ∉ [−m, W + m]` | m = 0 | `OUT_OF_FIELD` |
| 6 | `TagDistanceRule` | average tag distance `> max` | 6 m | `TOO_FAR` |
| 7 | `YawRateRule` | `|ω| > max` | 2π rad/s | `SPINNING_TOO_FAST` |

`StandardRejectionRules.geometry` is rules 1, 3, 4 and 5 only; `VisionTrust` (the older one-call
API) uses it. A new rule is one class implementing `RejectionRule` plus a new `RejectReason`; put it
in the list where its reason should win.

## Standard deviations

`DistanceSquaredStdDevModel` gives, for average tag distance *d*, tag count *n* and camera factor
*c*:

```text
σ_xy = b_lin · d² / n · c · trust(type).linear
σ_θ  = b_ang · d² / n · c · trust(type).angular
```

with `b_lin` = 0.02 m and `b_ang` = 0.06 rad by default. Why d²: a pixel of corner error is a
fixed angle, so the position error grows with distance, and the tag also shrinks in the image with
distance; together that is about d². Each extra tag is another independent look, so the variance
falls about 1/n *(the AdvantageKit template divides σ by n, which is what this does)*.

`trust(type)` is an `ObservationTrust(linearFactor, angularFactor)` chosen by the kind of solve:

| Solve | Default trust | Why |
| --- | --- | --- |
| MegaTag2 | (0.5, ∞) | handed the gyro heading, so steadier in x/y and says nothing about heading |
| Multi-tag (n ≥ 2, not MegaTag2) | (1, 1) | |
| Single tag | (1, 1) | ambiguity is already filtered |

An infinite factor stays infinite even at d = 0 (where 0·∞ would be NaN). The pose estimator
treats an infinite σ as "measures nothing".

Worked example: one PhotonVision tag at 3 m on a camera with `c` = 1 gives σ_xy = 0.02 · 9 = 0.18 m
and σ_θ = 0.54 rad; two tags at 2 m give σ_xy = 0.02 · 4 / 2 = 0.04 m. MegaTag2 with two tags at
2 m gives σ_xy = 0.02 m and σ_θ = ∞.

`MeasurementUse` then keeps only what you want: `FullPoseUse`, `TranslationOnlyUse` (σ_θ = ∞, the
gyro keeps the heading) or `HeadingOnlyUse` (σ_xy = ∞, re-zero a drifting gyro without moving the
pose). Each camera has its own `VisionPipeline`, so one camera can be heading-only.

## How the estimator weighs a pose

`SwerveOdometry` keeps an odometry-only pose, a 1.5 s history of it, and one **correction** that moves
odometry onto the field. A vision pose is compared with the corrected odometry at the moment the
picture was taken, and moves the correction by a share *K* of the difference:

```text
P  grows by  (0.04 m)² per meter driven + (0.005 m)² per second + slip      heading: gyro drift
K  = P / (P + σ²)          P  shrinks to  (1 − K) · P
```

*P* is how unsure the robot is of its own pose, σ is the camera's standard deviation from above. So:

- A **parked** robot averages its frames: *P* shrinks and each new frame moves it less.
- A robot that **drove far** or **slipped** believes the next frame more. Slip is the wheels and the gyro
  disagreeing about the turn.
- After **boot** the pose is unknown, so the first frame places the robot.
- With the gyro unplugged the wheels give the heading (`HeadingDrift.WHEEL_ENCODERS`), and vision counts
  more for it on its own.
- A pose more than **5σ** away is ignored. Each one raises the doubt (*P* × 1.5), so a robot that is
  confidently wrong comes back within about half a second.

`Odometry/StdDevs` logs √*P*. `drive.getPoseStdDevs()` gives it to robot code: wait for it to be small
before a long shot, or drive past a tag when it is large.

Against WPILib's estimator with default trust, simulated with 1.5% wheel error, a drifting gyro and one
tag 2.5 m away (`PoseEstimateComparisonTest`, RMS over 30 s):

| Driving | WPILib | Starforge |
| --- | --- | --- |
| Parked, 2% of frames a meter off | 9.0 cm, 2.5° | 0.8 cm, 0.5° |
| Driving and spinning, 2% of frames a meter off | 9.1 cm, 2.5° | 2.8 cm, 0.5° |
| Driving and spinning, clean camera | 4.9 cm, 2.5° | 2.7 cm, 0.3° |
| Close tag (1 m), clean camera | 1.2 cm, 0.8° | 0.8 cm, 0.1° |

These are simulated sensors. The real drift numbers need a robot
([page 16](16-open-questions.md#vision-and-align)).

## Latency compensation

The camera reports a capture time; `LatencyCompensation` subtracts `CameraConfig.extraLatencySeconds`
(latency the camera does not know about) and clamps the result to "now", so a bad clock never puts
a frame in the future. The estimator then applies the measurement at that past time and carries the
correction forward to now. When there is no extra latency and the time is not in the future, the observation
object is passed through unchanged (no allocation).

To measure the extra latency: spin the robot slowly in front of a tag and plot the accepted vision
heading against `Odometry/Robot`. The shift that lines them up is the latency left over.

## Tuning trust

1. Start with the defaults and one camera. Park the robot at measured spots (1, 2, 4 m from a tag)
   and log for ten seconds each.
2. In AdvantageScope, compare `Vision/<camera>/Accepted` with the tape-measured pose. The spread
   at each distance is the real σ; fit `b_lin` so σ ≈ `b_lin · d²` at one tag.
3. Raise `CameraConfig.stdDevFactor` above 1 for a camera that is mounted on a flexing part or
   sees tags at a glancing angle; lower it for the best camera.
4. Watch `Vision/<camera>/RejectReason` in a match log. Many `AMBIGUOUS` means the single-tag
   limit is too tight or the camera is far; many `SPINNING_TOO_FAST` means the drivers spin while
   scoring, and the yaw-rate limit may need to go up.
5. Drive a lap with vision on and off and compare `Odometry/Robot` with the replayed true pose in
   sim (`FieldSimulation/RobotPosition`).

## Drive to pose

`DriveToPoseController` (`swerve/align/DriveToPoseController.java`) is plain math, tested in
JUnit with a holonomic plant. Each loop:

1. Distance `d` from the robot to the goal and heading error `e = wrap(θ_goal − θ)`.
2. `DistanceProfile` steps a trapezoid profile on the distance left, from (d₀, −v₀) to (0, 0).
   `v₀` is the robot's measured speed toward the goal when the command starts, so taking over from
   the driver is smooth.
3. Distance rate = `setpoint.v · fade(d) + kP · (setpoint.d − d)`. `fade` is 0 inside
   `feedforwardFadeStartMeters` (2 cm) and 1 beyond `feedforwardFadeEndMeters` (10 cm), so the last
   centimeters are feedback only and the robot does not overshoot.
4. The velocity points along the line from the goal to the robot (a negative rate moves toward
   the goal).
5. `HeadingProfile` steps a trapezoid profile on the heading, unwrapped next to the setpoint so it
   always turns the short way; ω = `setpoint.ω + kP_θ · (setpoint.θ − θ)`. It starts from the
   measured turn rate.
6. `atGoal` is true once both errors stay inside `AlignTolerance` (2 cm, 1.5°) for
   `debounceSeconds` (0.1 s), counted from the loop time, not a clock.

In the closed-loop test (`DriveToPoseControllerTest`) a 3.6 m move with a 120° turn reaches the
goal in 1.86 s with no overshoot along the approach and 1.5 cm final error; starting at 2.5 m/s in
another direction it takes 1.56 s.

### Wiring

```java
FieldSymmetry symmetry =
    new RotationalFieldSymmetry();
AlignGoal nearestReefFace =
    new AllianceFlippedGoal(new NearestGoal(BLUE_REEF_POSES), symmetry, new DriverStationAlliance());
AlignConstraintsSource constraints =
    new SwitchedAlignConstraints(elevatorIsUp, AlignConstraints.slow(), AlignConstraints.fast());
DriveToPoseController controller =
    new DriveToPoseController(AlignGains.defaults(), AlignTolerance.defaults(), constraints);

driver.rightBumper().whileTrue(new DriveToPose(drive, nearestReefFace, controller, false));
autoStep = new DriveToPose(drive, new FixedGoal(SCORE_POSE), AlignConstraints.fast());
```

- Goals are written for the blue alliance. On red, `AllianceFlippedGoal` flips the robot into the
  blue half, picks the goal there (so "nearest" is still nearest), and flips the answer back.
  `RotationalFieldSymmetry` is for fields like 2025 and 2026; `MirroredFieldSymmetry` for 2023 and
  2024.
- The goal is chosen once, when the command starts. `endAtGoal = false` holds the pose while a
  button is held; `true` ends there (autos). `DriveToPose.atGoal()` works either way for rumble or
  LEDs.
- `elevatorIsUp` is any `BooleanSupplier` class (no lambdas); constraints are re-read every loop.

### Align assist

`AlignAssist` lets the driver translate with the stick while `AlignAssistController` turns the
robot:

```java
AlignAssistController aim =
    new AlignAssistController(
        new AimAtPoint(SPEAKER, Rotation2d.PI),
        new LaneSnap(LANE_POINT, Rotation2d.ZERO, LANE_KP, LANE_MAX_CORRECTION),
        AlignGains.defaults(),
        new FixedAlignConstraints(AlignConstraints.fast()));
driver.leftBumper().whileTrue(new AlignAssist(drive, driverInput, aim, new DriverStationAlliance()));
```

`HeadingTarget` picks the heading (`AimAtPoint` with an offset for which side faces it,
`FixedHeading`); `TranslationAssist` adjusts the driver's field velocity (`DriverTranslation`, or
`LaneSnap`: keep the driver's speed along a line and replace the sideways part with
`−kP · offset`, capped).

## Sim drive gains

`TunerSwerve.simDriveGains(driveMotor, massKg, wheelInertia, kp, kd)` builds `SimDriveGains` with
kV = `G · 2π / Kv_motor` from `DriveMotorModel`, so a robot never copies another robot's sim kV.
Orion's 0.91 V/(rot/s) is right for its ratio; Manta's 6.12:1 Kraken X60 FOC needs about 0.76
(`SimDriveGainsTest`). kA is the
real robot's own Slot0 kA, so the sim never follows better than the robot will;
`DriveMotorModel.expectedKaVoltsPerRotPerSecSq()` says what it should be.

## Logged keys

| Key | Kind | Unit |
| --- | --- | --- |
| `Vision/<camera>/Connected`, `PoseObservations`, `TagIds`, `LatestTargetObservation` | input | |
| `Vision/<camera>/Accepted`, `Rejected` | output | `Pose3d[]` |
| `Vision/<camera>/RejectReason` | output | `String[]`, one per rejected pose |
| `Vision/<camera>/StdDevs` | output | `double[]`, `[x, y, θ]` per accepted pose (m, m, rad) |
| `Vision/<camera>/TagPoses` | output | `Pose3d[]` of the tags seen |
| `Vision/Summary/AcceptedTotal` | output | count since boot |
| `Align/Goal` | output | `Pose2d` |
| `Align/Error/DistanceMeters`, `Align/Error/HeadingRadians` | output | m, rad |
| `Align/AtGoal` | output | bool |
| `Align/ProfileState/DistanceMeters`, `DistanceRateMetersPerSec`, `HeadingRadians`, `TurnRateRadPerSec` | output | the setpoints being followed |
| `Align/Assist/HeadingErrorRadians` | output | rad |

## AdvantageScope layout tip

Make one **3D Field** tab with: `Odometry/Robot` as the robot, `FieldSimulation/RobotPosition` as a
ghost (sim only), `Vision/<camera>/Accepted` as green vision targets, `Vision/<camera>/Rejected` as
red ones, `Vision/<camera>/TagPoses` as AprilTags and `Align/Goal` as a second ghost. Under it put a
**Line Graph** of `Align/Error/DistanceMeters` with `Align/ProfileState/DistanceMeters`, and a
discrete row for `Align/AtGoal` and `Vision/<camera>/RejectReason`. A red pose with no green one
next to it is a rule firing; the reason row says which.
