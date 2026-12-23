package org.team11785.starforge.aiming;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

class ShootOnTheMoveTest {
  private static final double EPSILON = 1e-9;
  private static final double CONVERGED_METERS = 0.002;
  private static final double RATE_TOLERANCE = 0.01;
  private static final double SMALL_STEP_SECONDS = 1e-4;
  private static final double STRONG_DECAY_PER_SECOND = 0.8;
  private static final Translation2d AT_CENTER = new Translation2d();
  private static final Translation2d BEHIND_CENTER = new Translation2d(-0.2, 0.0);

  private final InterpolatedShotMap map = HubShooter.map();
  private final Pose2d robot = new Pose2d(1.0, 1.5, Rotation2d.fromDegrees(20.0));

  @Test
  void aStillRobotAimsAtTheTarget() {
    MovingShotSolution shot = solver(AT_CENTER).solve(robot, new ChassisVelocities());
    Translation2d toTarget = HubShooter.TARGET_CENTER.minus(robot.getTranslation());

    assertEquals(HubShooter.TARGET_CENTER.getX(), shot.virtualTargetX(), EPSILON);
    assertEquals(toTarget.getNorm(), shot.distanceMeters(), EPSILON);
    assertEquals(
        toTarget.getAngle().orElseThrow().getRadians(), shot.fieldHeadingRadians(), EPSILON);
    assertEquals(map.flywheelRadiansPerSecond(toTarget.getNorm()), shot.flywheelRadiansPerSecond());
    assertEquals(0.0, shot.headingRateRadPerSec(), EPSILON);
  }

  @Test
  void aMovingRobotAimsWhereItsVelocityCarriesThePieceIn() {
    ChassisVelocities speeds = new ChassisVelocities(2.0, -1.0, 0.0);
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
    ChassisVelocities spin = new ChassisVelocities(0.0, 0.0, 3.0);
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
    assertHeadingRateMatches(new UndampedDrift());
  }

  @Test
  void theHeadingRateStillMatchesWithDrag() {
    assertHeadingRateMatches(new DragDrift(STRONG_DECAY_PER_SECOND));
  }

  private void assertHeadingRateMatches(PieceDrift drift) {
    ChassisVelocities speeds = new ChassisVelocities(1.5, 2.0, 0.0);
    ShootOnTheMove now = solver(AT_CENTER, drift);
    ShootOnTheMove later = solver(AT_CENTER, drift);
    double headingNow = now.solve(robot, speeds).fieldHeadingRadians();
    Pose2d moved =
        new Pose2d(
            robot.getX() + speeds.vx * SMALL_STEP_SECONDS,
            robot.getY() + speeds.vy * SMALL_STEP_SECONDS,
            robot.getRotation());
    double headingLater = later.solve(moved, speeds).fieldHeadingRadians();
    double measuredRate = (headingLater - headingNow) / SMALL_STEP_SECONDS;

    assertEquals(measuredRate, now.solution().headingRateRadPerSec(), RATE_TOLERANCE);
  }

  private ShootOnTheMove solver(Translation2d launcherOnRobot) {
    return solver(launcherOnRobot, new UndampedDrift());
  }

  private ShootOnTheMove solver(Translation2d launcherOnRobot, PieceDrift drift) {
    return new ShootOnTheMove(
        map, HubShooter.target(), launcherOnRobot, VirtualTargetSettings.DEFAULT, drift);
  }
}
