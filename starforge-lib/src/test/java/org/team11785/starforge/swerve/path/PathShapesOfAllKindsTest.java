package org.team11785.starforge.swerve.path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.swerve.align.AlignGains;
import org.team11785.starforge.swerve.align.AlignTolerance;
import org.team11785.starforge.swerve.align.HolonomicPlant;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** Paths nobody picked by hand: an auto must never crash, crawl or hang because of its points. */
class PathShapesOfAllKindsTest {
  private static final long SEED = 11785L;
  private static final int PATHS = 4000;
  private static final int SHOVES = 300;
  private static final int MOST_POINTS = 3;
  private static final double FIELD_HALF_LENGTH = 8.0;
  private static final double FIELD_HALF_WIDTH = 4.0;
  private static final double APART_METERS = 0.5;
  private static final double SLOWEST_AVERAGE_METERS_PER_SEC = 0.5;
  private static final double SHORTEST_ALLOWANCE_SECONDS = 2.0;
  private static final double LOOP_SECONDS = 0.02;
  private static final double GIVE_UP_SECONDS = 30.0;

  private final Random random = new Random(SEED);

  @Test
  void everyPathIsBuiltAndTakesASensibleTime() {
    for (int i = 0; i < PATHS; i++) {
      PathShape shape = randomShape();
      DrivePath path = new DrivePath(shape, PathTestShapes.LIMITS);
      double allowed = SHORTEST_ALLOWANCE_SECONDS + length(path) / SLOWEST_AVERAGE_METERS_PER_SEC;
      assertTrue(path.durationSeconds() > 0.0, shape.toString());
      assertTrue(path.durationSeconds() < allowed, path.durationSeconds() + " s for " + shape);
    }
  }

  @Test
  void aShoveInAnyDirectionNeverStrandsTheRobot() {
    DrivePath path = new DrivePath(PathTestShapes.CORNER, PathTestShapes.LIMITS);
    for (int i = 0; i < SHOVES; i++) {
      double when = random.nextDouble() * path.durationSeconds();
      Rotation2d direction = Rotation2d.fromRadians(random.nextDouble() * 2.0 * Math.PI);
      Translation2d shove = new Translation2d(random.nextDouble() * 1.5, direction);
      assertTrue(secondsToFinish(path, when, shove) < GIVE_UP_SECONDS, when + " s, " + shove);
    }
  }

  @Test
  void aPathToWhereTheRobotIsDoesNothing() {
    DrivePath path =
        new DrivePath(
            PathShape.between(Pose2d.ZERO, List.of(Translation2d.ZERO), Pose2d.ZERO),
            PathTestShapes.LIMITS);
    assertEquals(0.0, path.durationSeconds());
    assertEquals(Pose2d.ZERO, path.at(1.0).pose());
    assertEquals(new ChassisVelocities(), path.at(1.0).fieldVelocity());
  }

  @Test
  void aPointOnTopOfTheStartIsLeftOut() {
    Pose2d end = new Pose2d(2.0, 0.0, Rotation2d.ZERO);
    PathShape shape =
        PathShape.between(
            Pose2d.ZERO, List.of(Translation2d.ZERO, new Translation2d(1.0, 0.5)), end);
    assertEquals(1, shape.through().size());
    assertTrue(new DrivePath(shape, PathTestShapes.LIMITS).durationSeconds() > 0.0);
  }

  @Test
  void straightOutAndBackNeverGivesNotANumber() {
    Pose2d home = new Pose2d(1.0, 1.0, Rotation2d.ZERO);
    DrivePath path =
        new DrivePath(
            PathShape.between(home, List.of(new Translation2d(2.0, 1.0)), home),
            PathTestShapes.LIMITS);
    for (double t = 0.0; t < 2.0; t += LOOP_SECONDS) {
      PathSample sample = path.at(t);
      assertTrue(Double.isFinite(sample.fieldVelocity().omega + sample.fieldVelocity().vx));
      assertTrue(sample.pose().getTranslation().getDistance(home.getTranslation()) < 1.5);
    }
  }

  private double secondsToFinish(DrivePath path, double shoveAt, Translation2d shove) {
    PathFollower follower = new PathFollower(AlignGains.defaults(), AlignTolerance.defaults());
    follower.start(path);
    HolonomicPlant robot =
        new HolonomicPlant(PathTestShapes.CORNER.start(), new ChassisVelocities(), 0.05, 12.0);
    Translation2d moved = Translation2d.ZERO;
    double seconds = 0.0;
    while (!follower.isFinished() && seconds < GIVE_UP_SECONDS) {
      moved = seconds >= shoveAt ? shove : moved;
      Pose2d pose =
          new Pose2d(robot.pose().getTranslation().plus(moved), robot.pose().getRotation());
      robot.step(follower.calculate(pose, LOOP_SECONDS), LOOP_SECONDS);
      seconds += LOOP_SECONDS;
    }
    return seconds;
  }

  private PathShape randomShape() {
    List<Translation2d> points = new ArrayList<>();
    Translation2d last = randomPoint();
    Pose2d start = new Pose2d(last, randomHeading());
    int count = random.nextInt(MOST_POINTS + 1);
    for (int i = 0; i <= count; i++) {
      last = pointAwayFrom(last);
      points.add(last);
    }
    Translation2d end = points.remove(points.size() - 1);
    return PathShape.between(start, points, new Pose2d(end, randomHeading()));
  }

  private Translation2d pointAwayFrom(Translation2d last) {
    Translation2d point = randomPoint();
    while (point.getDistance(last) < APART_METERS) {
      point = randomPoint();
    }
    return point;
  }

  private Translation2d randomPoint() {
    return new Translation2d(
        (2.0 * random.nextDouble() - 1.0) * FIELD_HALF_LENGTH,
        (2.0 * random.nextDouble() - 1.0) * FIELD_HALF_WIDTH);
  }

  private Rotation2d randomHeading() {
    return Rotation2d.fromRadians(2.0 * Math.PI * random.nextDouble());
  }

  private static double length(DrivePath path) {
    Pose2d[] poses = path.drawing();
    double total = 0.0;
    for (int i = 1; i < poses.length; i++) {
      total += poses[i].getTranslation().getDistance(poses[i - 1].getTranslation());
    }
    return total;
  }
}
