package org.team11785.starforge.aiming;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import org.junit.jupiter.api.Test;

class ShootOnTheMoveTest {
  private static final double EPSILON = 1e-9;
  private static final double CONVERGED_METERS = 0.002;
  private static final double RATE_TOLERANCE = 0.01;
  private static final double SMALL_STEP_SECONDS = 1e-4;
  private static final Translation2d AT_CENTER = new Translation2d();
  private static final Translation2d BEHIND_CENTER = new Translation2d(-0.2, 0.0);

  private final InterpolatedShotMap map = HubShooter.map();
  private final Pose2d robot = new Pose2d(1.0, 1.5, Rotation2d.fromDegrees(20.0));

  @Test
  void aStillRobotAimsAtTheTarget() {
    MovingShotSolution shot = solver(AT_CENTER).solve(robot, new ChassisSpeeds());
    Translation2d toTarget = HubShooter.TARGET_CENTER.minus(robot.getTranslation());

    assertEquals(HubShooter.TARGET_CENTER.getX(), shot.virtualTargetX(), EPSILON);
    assertEquals(toTarget.getNorm(), shot.distanceMeters(), EPSILON);
    assertEquals(toTarget.getAngle().getRadians(), shot.fieldHeadingRadians(), EPSILON);
    assertEquals(map.flywheelRadiansPerSecond(toTarget.getNorm()), shot.flywheelRadiansPerSecond());
    assertEquals(0.0, shot.headingRateRadPerSec(), EPSILON);
  }

  @Test
  void aMovingRobotAimsWhereItsVelocityCarriesThePieceIn() {
    ChassisSpeeds speeds = new ChassisSpeeds(2.0, -1.0, 0.0);
    MovingShotSolution shot = solver(AT_CENTER).solve(robot, speeds);
    double flightSeconds = map.timeOfFlightSeconds(shot.distanceMeters());

    assertTrue(shot.converged());
    assertEquals(
        HubShooter.TARGET_CENTER.getX() - 2.0 * flightSeconds,
        shot.virtualTargetX(),
        CONVERGED_METERS);
    assertEquals(
        HubShooter.TARGET_CENTER.getY() + 1.0 * flightSeconds,
        shot.virtualTargetY(),
        CONVERGED_METERS);
  }

  @Test
  void aSpinningRobotAddsTheLaunchersSwing() {
    ChassisSpeeds spin = new ChassisSpeeds(0.0, 0.0, 3.0);
    MovingShotSolution shot = solver(BEHIND_CENTER).solve(robot, spin);
    Translation2d launcherOffset = BEHIND_CENTER.rotateBy(robot.getRotation());
    double flightSeconds = map.timeOfFlightSeconds(shot.distanceMeters());
    double swingY = 3.0 * launcherOffset.getX();

    assertEquals(robot.getX() + launcherOffset.getX(), shot.launcherX(), EPSILON);
    assertEquals(
        HubShooter.TARGET_CENTER.getY() - swingY * flightSeconds,
        shot.virtualTargetY(),
        CONVERGED_METERS);
  }

  @Test
  void theHeadingRateMatchesHowTheAimTurnsAsTheRobotDrives() {
    ChassisSpeeds speeds = new ChassisSpeeds(1.5, 2.0, 0.0);
    ShootOnTheMove now = solver(AT_CENTER);
    ShootOnTheMove later = solver(AT_CENTER);
    double headingNow = now.solve(robot, speeds).fieldHeadingRadians();
    Pose2d moved =
        new Pose2d(
            robot.getX() + speeds.vxMetersPerSecond * SMALL_STEP_SECONDS,
            robot.getY() + speeds.vyMetersPerSecond * SMALL_STEP_SECONDS,
            robot.getRotation());
    double headingLater = later.solve(moved, speeds).fieldHeadingRadians();
    double measuredRate = (headingLater - headingNow) / SMALL_STEP_SECONDS;

    assertEquals(measuredRate, now.solution().headingRateRadPerSec(), RATE_TOLERANCE);
  }

  private ShootOnTheMove solver(Translation2d launcherOnRobot) {
    return new ShootOnTheMove(
        map, HubShooter.target(), launcherOnRobot, VirtualTargetSettings.DEFAULT);
  }
}
