package org.team11785.starforge.swerve.tuner;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.swerve.SwerveDrivetrainConstants;
import com.ctre.phoenix6.swerve.SwerveModuleConstants;
import edu.wpi.first.math.system.plant.DCMotor;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.swerve.DriveConfig;
import org.team11785.starforge.swerve.sim.SwerveModuleSimSpec;
import org.team11785.starforge.swerve.steer.SteerControlSpec;

class TunerSwerveTest {
  private static final double EPSILON = 1e-9;
  private static final double HALF_TRACK_METERS = 0.3;
  private static final double WHEEL_RADIUS_METERS = 0.0508;
  private static final double DRIVE_RATIO = 6.75;
  private static final double STEER_RATIO = 12.8;
  private static final double SLIP_AMPS = 120.0;
  private static final double SPEED_AT_12_VOLTS = 4.5;
  private static final double STEER_KP_PER_ROTATION = 2.0 * Math.PI * 10.0;
  private static final double STEER_KV_PER_ROTATION = 1.5;

  private final TunerSwerve swerve =
      new TunerSwerve(
          new CANBus("rio"),
          new SwerveDrivetrainConstants(),
          SPEED_AT_12_VOLTS,
          List.of(
              module(HALF_TRACK_METERS, HALF_TRACK_METERS),
              module(HALF_TRACK_METERS, -HALF_TRACK_METERS),
              module(-HALF_TRACK_METERS, HALF_TRACK_METERS),
              module(-HALF_TRACK_METERS, -HALF_TRACK_METERS)));

  @Test
  void driveConfigTakesTheModuleMeasurements() {
    DriveConfig config = swerve.driveConfig();
    assertEquals(WHEEL_RADIUS_METERS, config.wheelRadiusMeters(), EPSILON);
    assertEquals(DRIVE_RATIO, config.driveGearRatio(), EPSILON);
    assertEquals(SLIP_AMPS, config.slipCurrentAmps(), EPSILON);
    assertEquals(SPEED_AT_12_VOLTS, config.maxLinearSpeedMetersPerSec(), EPSILON);
    assertEquals(-HALF_TRACK_METERS, config.moduleTranslations()[3].getY(), EPSILON);
  }

  @Test
  void steerGainsBecomePerRadian() {
    SteerControlSpec steer = swerve.steerControlSpec();
    assertEquals(10.0, steer.gains().kpVoltsPerRadian(), EPSILON);
    assertEquals(STEER_KV_PER_ROTATION, steer.configuredKvVoltsPerRotPerSec(), EPSILON);
  }

  @Test
  void simSpecUsesTheSteerRatio() {
    SwerveModuleSimSpec spec =
        swerve.moduleSimSpec(DCMotor.getKrakenX60(1), DCMotor.getFalcon500(1));
    assertEquals(STEER_RATIO, spec.steerGearRatio(), EPSILON);
    assertEquals(SLIP_AMPS, spec.driveCurrentLimitAmps(), EPSILON);
  }

  private static SwerveModuleConstants<
          TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      module(double x, double y) {
    return new SwerveModuleConstants<
            TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>()
        .withLocationX(x)
        .withLocationY(y)
        .withWheelRadius(WHEEL_RADIUS_METERS)
        .withDriveMotorGearRatio(DRIVE_RATIO)
        .withSteerMotorGearRatio(STEER_RATIO)
        .withSlipCurrent(SLIP_AMPS)
        .withSteerMotorGains(
            new Slot0Configs().withKP(STEER_KP_PER_ROTATION).withKV(STEER_KV_PER_ROTATION))
        .withSteerMotorInitialConfigs(new TalonFXConfiguration())
        .withDriveMotorInitialConfigs(new TalonFXConfiguration())
        .withEncoderInitialConfigs(new CANcoderConfiguration());
  }
}
