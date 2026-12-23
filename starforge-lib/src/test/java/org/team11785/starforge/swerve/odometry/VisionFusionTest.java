package org.team11785.starforge.swerve.odometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.trust.MeasurementStdDevs;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.SwerveModulePosition;

/** What a vision pose does to the estimate of a robot that is not moving. */
class VisionFusionTest {
  private static final double SAMPLE_SECONDS = 0.02;
  private static final double SETTLE_SECONDS = 5.0;
  private static final double RECOVERY_SECONDS = 1.0;
  private static final double FAR_METERS = 2.0;
  private static final double CLOSE_METERS = 0.05;
  private static final MeasurementStdDevs GOOD_FRAME = new MeasurementStdDevs(0.03, 0.05);
  private static final MeasurementStdDevs POSITION_ONLY =
      new MeasurementStdDevs(0.03, Double.POSITIVE_INFINITY);
  private static final Pose2d TRUTH = new Pose2d(1.0, 2.0, Rotation2d.ZERO);
  private static final Pose2d ELSEWHERE = new Pose2d(1.0 + FAR_METERS, 2.0, Rotation2d.ZERO);

  private StarforgeRobot robot;

  @BeforeEach
  void setUp() {
    robot = new StarforgeRobot();
  }

  @Test
  void theFirstFrameAfterBootPlacesTheRobot() {
    robot.sample(SAMPLE_SECONDS);
    robot.see(TRUTH, SAMPLE_SECONDS, GOOD_FRAME);

    assertEquals(TRUTH.getX(), robot.pose().getX(), CLOSE_METERS);
    assertEquals(TRUTH.getY(), robot.pose().getY(), CLOSE_METERS);
  }

  @Test
  void oneWildFrameIsIgnoredOnceTheRobotIsSure() {
    double now = robot.stareAt(TRUTH, 0.0, SETTLE_SECONDS, GOOD_FRAME);

    robot.see(ELSEWHERE, now, GOOD_FRAME);

    assertEquals(TRUTH.getX(), robot.pose().getX(), CLOSE_METERS);
  }

  @Test
  void aCameraThatKeepsInsistingWins() {
    double now = robot.stareAt(TRUTH, 0.0, SETTLE_SECONDS, GOOD_FRAME);

    robot.stareAt(ELSEWHERE, now, now + RECOVERY_SECONDS, GOOD_FRAME);

    assertEquals(ELSEWHERE.getX(), robot.pose().getX(), CLOSE_METERS);
  }

  @Test
  void aPositionOnlyFrameLeavesTheHeadingAlone() {
    Rotation2d heading = Rotation2d.fromDegrees(30.0);
    robot.placeAt(new Pose2d(0.0, 0.0, heading));
    robot.stareAt(new Pose2d(0.2, 0.0, Rotation2d.PI), 0.0, SETTLE_SECONDS, POSITION_ONLY);

    assertEquals(0.2, robot.pose().getX(), CLOSE_METERS);
    assertEquals(heading.getDegrees(), robot.pose().getRotation().getDegrees(), 1e-6);
  }

  @Test
  void visionNeverTouchesTheRawHeading() {
    Pose2d turned = new Pose2d(0.0, 0.0, Rotation2d.fromDegrees(15.0));
    robot.stareAt(turned, 0.0, SETTLE_SECONDS, GOOD_FRAME);

    assertEquals(15.0, robot.pose().getRotation().getDegrees(), 0.5);
    assertEquals(0.0, robot.rawHeading().getDegrees(), 1e-9);
  }

  @Test
  void aLateFrameFromASlowCameraDoesNotUndoANewerOne() {
    robot.sample(SAMPLE_SECONDS);
    robot.sample(2 * SAMPLE_SECONDS);
    robot.see(TRUTH, 2 * SAMPLE_SECONDS, GOOD_FRAME);
    double sure = robot.positionStdDev();

    robot.see(TRUTH, SAMPLE_SECONDS, GOOD_FRAME);

    assertEquals(TRUTH.getX(), robot.pose().getX(), CLOSE_METERS);
    assertTrue(robot.positionStdDev() < sure);
  }

  @Test
  void aFrameFromBeforeAResetIsDropped() {
    robot.sample(SAMPLE_SECONDS);
    robot.placeAt(TRUTH);
    robot.sample(2 * SAMPLE_SECONDS);

    robot.see(ELSEWHERE, SAMPLE_SECONDS, GOOD_FRAME);

    assertEquals(TRUTH.getX(), robot.pose().getX(), 1e-9);
  }

  @Test
  void aWheelSlipMakesTheRobotLessSure() {
    double now = robot.stareAt(TRUTH, 0.0, SETTLE_SECONDS, GOOD_FRAME);
    double sure = robot.positionStdDev();

    robot.turnGyroWithoutWheels(Rotation2d.fromDegrees(20.0));
    robot.sample(now + SAMPLE_SECONDS);

    assertTrue(robot.positionStdDev() > 5.0 * sure);
  }

  /** A parked robot with {@link SwerveOdometry} on it. */
  private static class StarforgeRobot {
    private final SettableHeading gyro = new SettableHeading();
    private final SwerveOdometry odometry = new SwerveOdometry(EstimatorTrial.kinematics(), gyro);
    private final SwerveModulePosition[] wheels = EstimatorTrial.start();

    void placeAt(Pose2d pose) {
      odometry.resetPose(pose, wheels);
    }

    void sample(double seconds) {
      odometry.addSample(seconds, 0, wheels);
    }

    void see(Pose2d pose, double seconds, MeasurementStdDevs stdDevs) {
      odometry.addVisionMeasurement(pose, seconds, stdDevs.toMatrix());
    }

    double stareAt(Pose2d pose, double from, double until, MeasurementStdDevs stdDevs) {
      double seconds = from;
      while (seconds < until) {
        seconds += SAMPLE_SECONDS;
        sample(seconds);
        see(pose, seconds, stdDevs);
      }
      return seconds;
    }

    void turnGyroWithoutWheels(Rotation2d turn) {
      gyro.heading = gyro.heading.plus(turn);
    }

    Pose2d pose() {
      return odometry.getPose();
    }

    Rotation2d rawHeading() {
      return odometry.getRawHeading();
    }

    double positionStdDev() {
      return odometry.getPoseStdDevs().linearMeters();
    }
  }
}
