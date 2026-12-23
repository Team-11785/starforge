# 32. Follow a path

Drive a curve in auto without a vendor library. PathPlanner has no WPILib 2027 release yet, and
[drive-to-pose](25-align-and-vision.md) only goes in a straight line; `swerve.path` fills the gap.

## Write one

```java
PathShape around = PathShape.between(
    new Pose2d(6.27, 2.03, Rotation2d.PI),
    List.of(new Translation2d(3.4, 1.2), new Translation2d(3.4, -1.2)),
    new Pose2d(6.0, -2.0, Rotation2d.CW_PI_2));

DrivePath path = new DrivePath(around, wheelLimits.share(0.8));

addCommands(
    new ResetOdometry(drive, around.start()),
    new FollowPath(drive, new FixedPath(path)),
    new DriveToPose(drive, new FixedGoal(around.end()), AlignConstraints.slow()));
```

- The poses' rotations are where the robot **faces**. Where it **travels** is worked out from the points;
  use the full `PathShape` constructor to choose it.
- `wheelLimits` is the `WheelLimits` the drive uses
  ([page 21](21-add-a-swerve-drive.md#ask-the-wheels-only-for-what-they-can-do)). `share(0.8)` keeps a fifth
  back for turning and for catching up.
- Build paths when the robot starts, not when the auto does.
- For both alliances, write the path for blue and use `AlliancePath` in place of `FixedPath`.

The template has this auto as "Example: follow a path", and its sim check drives it.

## How it picks the speed

A wheel has one amount of grip for everything. Going round a curve of curvature κ at speed *v* takes
`v² · κ` of it, and what is left is there for speeding up or braking:

```text
top speed in the corner = √(0.9 · grip / κ)
speeding up or braking  = √(grip² − (v² · κ)²)      and never more than the motors can push
```

So the robot brakes before a tight corner and speeds up out of it, with no speeds to tune
(`swerve/path/GripConstraint.java`).

## How it stays on the path

`PathFollower` runs the path's own velocity plus a push back toward the target
(`AlignGains.translationKp`, `rotationKp`). If something puts the robot more than 0.4 m away, say a
defender, the path stands still until the robot is back, so it goes on along the curve instead of
cutting the corner. A robot held for good never finishes the path: put a `withTimeout` on it if the auto has
something else to do. The command ends within `AlignTolerance` of the end, or half a second after the path does.

## Logged keys

| Key | Meaning |
| --- | --- |
| `Path/Drawing` | the whole curve as poses, once at the start; drop it on AdvantageScope's field |
| `Path/DurationSeconds` | how long the path should take |
| `Path/Target` | where the robot should be now |
| `Path/ErrorMeters` | how far it is from there |
| `Path/SecondsLeft` | time to the end; stands still while the path waits |

## What it was tested on

To turn on the spot, use `DriveToPose`; a path without a length has no time to turn in.

Unit tests build 4,000 random paths, shove the robot off one 300 times, check the acceleration along a cornering path against the grip, the red path against the
blue one, and follow with a laggy model of the robot. In the template's physics sim the example, a
6.6 m bend, took 2.9 s against 2.8 s planned and ended 3 cm from its goal. It has not run on a robot.

There is no drawing tool: the points are written in code. When PathPlanner releases for 2027, the
`swerve.pathplanner` package does the same job from its editor.
