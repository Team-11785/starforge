package org.team11785.starforge.swerve.path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.swerve.align.AlignGains;
import org.team11785.starforge.swerve.align.AlignTolerance;
import org.team11785.starforge.swerve.align.HolonomicPlant;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

class PathFollowerTest {
  private static final double LOOP_SECONDS = 0.02;
  private static final double LAG_SECONDS = 0.05;
  private static final double PLANT_ACCELERATION = 12.0;
  private static final double GIVE_UP_SECONDS = 10.0;

  private final DrivePath path = new DrivePath(PathTestShapes.CORNER, PathTestShapes.LIMITS);
  private final PathFollower follower =
      new PathFollower(AlignGains.defaults(), AlignTolerance.defaults());
  private double worstErrorMeters = 0.0;

  @Test
  void aLaggyRobotStaysOnThePathAndStopsAtItsEnd() {
    HolonomicPlant robot = robotAt(PathTestShapes.CORNER.start());
    follower.start(path);
    double seconds = driveToTheEnd(robot);
    assertTrue(worstErrorMeters < 0.2, "" + worstErrorMeters);
    assertTrue(seconds < path.durationSeconds() + 0.5, "" + seconds);
    assertAtTheEnd(robot);
  }

  @Test
  void aBadStartIsCorrectedOnTheWay() {
    HolonomicPlant robot = robotAt(new Pose2d(-0.2, 0.2, Rotation2d.fromDegrees(-15.0)));
    follower.start(path);
    driveToTheEnd(robot);
    assertAtTheEnd(robot);
  }

  @Test
  void thePathWaitsForARobotThatIsHeldBack() {
    Pose2d held = PathTestShapes.CORNER.start();
    follower.start(path);
    for (double t = 0.0; t < GIVE_UP_SECONDS; t += LOOP_SECONDS) {
      follower.calculate(held, LOOP_SECONDS);
    }
    assertTrue(follower.secondsLeft() > path.durationSeconds() / 2.0);
    assertTrue(follower.errorMeters() < 2.0 * PathFollower.WAIT_BEYOND_METERS);
    assertTrue(!follower.isFinished());
  }

  private double driveToTheEnd(HolonomicPlant robot) {
    double seconds = 0.0;
    while (!follower.isFinished() && seconds < GIVE_UP_SECONDS) {
      robot.step(follower.calculate(robot.pose(), LOOP_SECONDS), LOOP_SECONDS);
      worstErrorMeters = Math.max(worstErrorMeters, follower.errorMeters());
      seconds += LOOP_SECONDS;
    }
    return seconds;
  }

  private void assertAtTheEnd(HolonomicPlant robot) {
    assertEquals(0.0, robot.pose().getTranslation().getDistance(path.end().getTranslation()), 0.05);
    assertEquals(
        0.0, robot.pose().getRotation().minus(path.end().getRotation()).getRadians(), 0.05);
  }

  private static HolonomicPlant robotAt(Pose2d start) {
    return new HolonomicPlant(start, new ChassisVelocities(), LAG_SECONDS, PLANT_ACCELERATION);
  }
}
