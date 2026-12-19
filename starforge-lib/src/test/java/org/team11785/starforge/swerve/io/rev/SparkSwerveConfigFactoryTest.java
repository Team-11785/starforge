package org.team11785.starforge.swerve.io.rev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.geometry.Translation2d;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.hardware.rev.RecordingSparkConfigTarget;
import org.team11785.starforge.hardware.rev.SparkHardware;
import org.team11785.starforge.hardware.rev.SparkSettings;
import org.team11785.starforge.swerve.sim.DriveMotorModel;
import org.team11785.starforge.swerve.tuner.DriveFeedforwardCheck;

class SparkSwerveConfigFactoryTest {
  private static final double EPSILON = 1e-9;
  private static final double ODOMETRY_HZ = 100.0;
  private static final double DRIVE_RATIO = 4.71;
  private static final double STEER_RATIO = 9424.0 / 203.0;
  private static final double WHEEL_RADIUS_METERS = 0.0381;
  private static final double ROBOT_MASS_KG = 50.0;
  private static final double WHEEL_INERTIA = 0.01;
  private static final double KV_PER_WHEEL_RAD = 0.32;
  private static final double KP_PER_WHEEL_RAD = 0.6;
  private static final SparkSteerGains STEER_GAINS = new SparkSteerGains(6.0, 0.06);
  private static final SparkModuleConstants FRONT_LEFT =
      SparkModuleConstants.dataPort(1, 2, false, 0.0, new Translation2d(0.3, 0.3));

  private final SparkSettings settings = SparkSettings.defaults();
  private final RecordingSparkConfigTarget target = new RecordingSparkConfigTarget();

  @Test
  void driveEncoderCountsWheelRadians() {
    SparkSwerveConfigFactory.drive(target, constants(gains()), FRONT_LEFT, settings, ODOMETRY_HZ);

    assertEquals(2.0 * Math.PI / DRIVE_RATIO, target.positionFactor, EPSILON);
    assertEquals(2.0 * Math.PI / DRIVE_RATIO / 60.0, target.velocityFactor, EPSILON);
  }

  @Test
  void driveGainsGoToTheSparkPerWheelRadian() {
    SparkSwerveConfigFactory.drive(target, constants(gains()), FRONT_LEFT, settings, ODOMETRY_HZ);

    assertEquals(KV_PER_WHEEL_RAD, target.kV[0], EPSILON);
    assertEquals(KP_PER_WHEEL_RAD / 12.0, target.kP[0], EPSILON);
  }

  @Test
  void encoderFramesRunAtTheOdometryRate() {
    SparkSwerveConfigFactory.drive(target, constants(gains()), FRONT_LEFT, settings, ODOMETRY_HZ);

    assertEquals(10, target.periods.encoderPeriodMs());
  }

  @Test
  void steerWrapsOnModuleRadians() {
    SparkSwerveConfigFactory.steer(target, constants(gains()), settings, ODOMETRY_HZ);

    assertEquals(2.0 * Math.PI / STEER_RATIO, target.positionFactor, EPSILON);
    assertTrue(target.wrapping);
    assertEquals(-Math.PI, target.wrapMin, EPSILON);
    assertEquals(Math.PI, target.wrapMax, EPSILON);
    assertEquals(6.0 / 12.0, target.kP[0], EPSILON);
    assertEquals(0.06 * 1000.0 / 12.0, target.kD[0], EPSILON);
  }

  @Test
  void perMotorRotationGainsAreMultipliedByTheRatioThenMadePerRadian() {
    SparkDriveGains fromMotor = SparkDriveGains.perMotorRotation(0.0, 0.1, 0.12, 0.0, DRIVE_RATIO);

    assertEquals(0.12 * DRIVE_RATIO / (2.0 * Math.PI), fromMotor.kvVoltsPerRadPerSec(), EPSILON);
    assertEquals(0.12 * DRIVE_RATIO, fromMotor.kvVoltsPerWheelRotPerSec(), EPSILON);
  }

  @Test
  void feedforwardCheckAcceptsModelGainsAndFlagsPerMotorRotationGains() {
    SparkSwerve swerve = new SparkSwerve(constants(gains()), List.of(FRONT_LEFT));
    DriveMotorModel model = swerve.driveMotorModel(ROBOT_MASS_KG, WHEEL_INERTIA);
    double modelKvPerWheelRot = model.expectedKvVoltsPerRotPerSec();
    double motorKv = modelKvPerWheelRot / DRIVE_RATIO;

    DriveFeedforwardCheck right =
        new SparkSwerve(
                constants(SparkDriveGains.perMotorRotation(0.0, 0.1, motorKv, 0.0, DRIVE_RATIO)),
                List.of(FRONT_LEFT))
            .driveFeedforwardCheck(model);
    DriveFeedforwardCheck wrong =
        new SparkSwerve(
                constants(SparkDriveGains.perWheelRotation(0.0, 0.1, motorKv, 0.0)),
                List.of(FRONT_LEFT))
            .driveFeedforwardCheck(model);

    assertFalse(right.isKvInMotorRotations());
    assertTrue(wrong.isKvInMotorRotations());
  }

  private static SparkDriveGains gains() {
    return new SparkDriveGains(KP_PER_WHEEL_RAD, 0.1, KV_PER_WHEEL_RAD, 0.0);
  }

  private static SparkSwerveConstants constants(SparkDriveGains driveGains) {
    return new SparkSwerveConstants(
        SparkHardware.sparkMaxNeo(),
        SparkHardware.sparkMaxNeo550(),
        DRIVE_RATIO,
        STEER_RATIO,
        WHEEL_RADIUS_METERS,
        50.0,
        20.0,
        driveGains,
        STEER_GAINS,
        true,
        SteerEncoderType.SPARK_DATA_PORT,
        true,
        "rio",
        4.8,
        0.1,
        0.1);
  }
}
