package org.team11785.starforge.simulation.gamepiece;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.kinematics.ChassisVelocities;

class LaunchKinematicsTest {
  private static final double EPSILON = 1e-9;
  private static final double EXIT_SPEED = 4.0;
  private static final double EXIT_FORWARD_METERS = 0.5;
  private static final double EXIT_HEIGHT_METERS = 0.3;
  private static final double THIRTY_DEGREES = Math.toRadians(30.0);
  private static final double SPIN_RAD_PER_SEC = 2.0;
  private static final ChassisVelocities STANDING = new ChassisVelocities();

  /** At (1, 2) facing +Y (90°). */
  private static final Pose2d ROBOT = new Pose2d(1.0, 2.0, Rotation2d.CCW_90DEG);

  /** Half a meter ahead of the robot center, 30° above the horizon. */
  private static final Pose3d EXIT_UP_30 =
      new Pose3d(
          EXIT_FORWARD_METERS, 0.0, EXIT_HEIGHT_METERS, new Rotation3d(0.0, -THIRTY_DEGREES, 0.0));

  @Test
  void exitPointIsRotatedOntoTheField() {
    ProjectileStart start = LaunchKinematics.start(ROBOT, STANDING, EXIT_UP_30, EXIT_SPEED);

    assertEquals(1.0, start.fieldPosition().getX(), EPSILON);
    assertEquals(2.5, start.fieldPosition().getY(), EPSILON);
    assertEquals(EXIT_HEIGHT_METERS, start.heightMeters(), EPSILON);
  }

  @Test
  void exitSpeedSplitsIntoGroundAndVerticalParts() {
    ProjectileStart start = LaunchKinematics.start(ROBOT, STANDING, EXIT_UP_30, EXIT_SPEED);

    assertEquals(EXIT_SPEED * 0.5, start.verticalSpeedMetersPerSec(), EPSILON);
    assertEquals(0.0, start.horizontalVelocityMetersPerSec().getX(), EPSILON);
    assertEquals(
        EXIT_SPEED * Math.cos(THIRTY_DEGREES),
        start.horizontalVelocityMetersPerSec().getY(),
        EPSILON);
  }

  @Test
  void robotMotionAndSpinAddToThePiece() {
    ChassisVelocities movingAndSpinning = new ChassisVelocities(1.0, 0.0, SPIN_RAD_PER_SEC);
    Pose3d levelExit = new Pose3d(EXIT_FORWARD_METERS, 0.0, EXIT_HEIGHT_METERS, Rotation3d.ZERO);

    ProjectileStart start = LaunchKinematics.start(ROBOT, movingAndSpinning, levelExit, 0.0);

    assertEquals(
        1.0 - SPIN_RAD_PER_SEC * 0.5, start.horizontalVelocityMetersPerSec().getX(), EPSILON);
    assertEquals(0.0, start.horizontalVelocityMetersPerSec().getY(), EPSILON);
  }

  @Test
  void sidewaysExitLaunchesSideways() {
    Pose3d leftExit = new Pose3d(0.0, 0.0, 0.0, new Rotation3d(0.0, 0.0, Math.PI / 2.0));
    Pose2d facingX = new Pose2d(0.0, 0.0, Rotation2d.ZERO);

    ProjectileStart start = LaunchKinematics.start(facingX, STANDING, leftExit, EXIT_SPEED);

    assertEquals(0.0, start.horizontalVelocityMetersPerSec().getX(), EPSILON);
    assertEquals(EXIT_SPEED, start.horizontalVelocityMetersPerSec().getY(), EPSILON);
    assertEquals(0.0, start.verticalSpeedMetersPerSec(), EPSILON);
  }
}
