package org.team11785.starforge.swerve.path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.field.RotationalFieldSymmetry;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

class DrivePathTest {
  private static final double STEP_SECONDS = 0.02;
  private static final double EPSILON = 1e-6;
  private static final double TEN_PERCENT_OVER = 1.1;
  private static final double CLOSE_METERS = 0.05;

  private final DrivePath corner = new DrivePath(PathTestShapes.CORNER, PathTestShapes.LIMITS);

  @Test
  void itStartsAndEndsWhereAskedStandingStill() {
    PathSample start = corner.at(0.0);
    PathSample end = corner.at(corner.durationSeconds() + 1.0);
    assertEquals(PathTestShapes.CORNER.start(), start.pose());
    assertEquals(0.0, speed(start), EPSILON);
    assertEquals(3.5, end.pose().getX(), EPSILON);
    assertEquals(3.0, end.pose().getY(), EPSILON);
    assertEquals(Math.PI / 2.0, end.pose().getRotation().getRadians(), EPSILON);
    assertEquals(0.0, speed(end), EPSILON);
  }

  @Test
  void itPassesThroughThePoint() {
    double nearest = Double.POSITIVE_INFINITY;
    for (double t = 0.0; t < corner.durationSeconds(); t += STEP_SECONDS / 2.0) {
      nearest =
          Math.min(
              nearest,
              corner
                  .at(t)
                  .pose()
                  .getTranslation()
                  .getDistance(PathTestShapes.CORNER.through().get(0)));
    }
    assertEquals(0.0, nearest, CLOSE_METERS);
  }

  /** Cornering and speeding up together, measured from the samples and not from the generator. */
  @Test
  void theWholeAccelerationStaysWithinTheGrip() {
    double worst = 0.0;
    double fastest = 0.0;
    for (double t = 0.0; t + STEP_SECONDS < corner.durationSeconds(); t += STEP_SECONDS) {
      ChassisVelocities now = corner.at(t).fieldVelocity();
      ChassisVelocities next = corner.at(t + STEP_SECONDS).fieldVelocity();
      worst = Math.max(worst, Math.hypot(next.vx - now.vx, next.vy - now.vy) / STEP_SECONDS);
      fastest = Math.max(fastest, speed(corner.at(t)));
    }
    assertTrue(worst <= PathTestShapes.LIMITS.gripMetersPerSecSq() * TEN_PERCENT_OVER, "" + worst);
    assertTrue(fastest <= PathTestShapes.LIMITS.topSpeedMetersPerSec() + EPSILON);
    assertTrue(fastest > 0.75 * PathTestShapes.LIMITS.topSpeedMetersPerSec(), "" + fastest);
  }

  @Test
  void theVelocityIsTheSlopeOfThePose() {
    double middle = corner.durationSeconds() / 2.0;
    PathSample now = corner.at(middle);
    PathSample next = corner.at(middle + 0.001);
    assertEquals((next.pose().getX() - now.pose().getX()) / 0.001, now.fieldVelocity().vx, 0.05);
    assertEquals(
        next.pose().getRotation().minus(now.pose().getRotation()).getRadians() / 0.001,
        now.fieldVelocity().omega,
        0.05);
  }

  @Test
  void aStraightPathNeedsNoPointsBetween() {
    Pose2d end = new Pose2d(-2.0, 0.0, Rotation2d.ZERO);
    DrivePath straight =
        new DrivePath(PathShape.between(Pose2d.ZERO, List.of(), end), PathTestShapes.LIMITS);
    PathSample middle = straight.at(straight.durationSeconds() / 2.0);
    assertTrue(middle.fieldVelocity().vx < 0.0);
    assertEquals(0.0, middle.pose().getRotation().getRadians(), EPSILON);
  }

  @Test
  void theOtherAllianceDrivesTheSamePathTurnedAround() {
    RotationalFieldSymmetry symmetry = new RotationalFieldSymmetry();
    DrivePath flipped =
        new DrivePath(PathTestShapes.CORNER.flipped(symmetry), PathTestShapes.LIMITS);
    assertEquals(corner.durationSeconds(), flipped.durationSeconds(), 1e-3);
    Pose2d expected = symmetry.flip(corner.at(1.0).pose());
    Pose2d actual = flipped.at(1.0).pose();
    assertEquals(0.0, expected.getTranslation().getDistance(actual.getTranslation()), 0.01);
    assertEquals(0.0, expected.getRotation().minus(actual.getRotation()).getRadians(), 0.01);
  }

  private static double speed(PathSample sample) {
    return Math.hypot(sample.fieldVelocity().vx, sample.fieldVelocity().vy);
  }
}
