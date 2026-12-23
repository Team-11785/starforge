package org.team11785.starforge.swerve.io.rev;

import java.util.List;
import org.team11785.starforge.hardware.phoenix.PhoenixOdometryThread;
import org.team11785.starforge.hardware.phoenix.PhoenixSignals;
import org.team11785.starforge.hardware.rev.SparkSettings;
import org.team11785.starforge.swerve.DriveConfig;
import org.team11785.starforge.swerve.io.ModuleIO;
import org.team11785.starforge.swerve.sim.DriveMotorModel;
import org.team11785.starforge.swerve.sim.SwerveModuleSimSpec;
import org.team11785.starforge.swerve.steer.SteerControlSpec;
import org.team11785.starforge.swerve.steer.SteerExpoConstants;
import org.team11785.starforge.swerve.steer.SteerGains;
import org.team11785.starforge.swerve.tuner.DriveFeedforwardCheck;
import org.wpilib.math.geometry.Translation2d;

/**
 * A Spark swerve seen through the library's configs, the REV counterpart of {@code TunerSwerve}.
 * Unlike Tuner X constants these name the motors, so the motor model needs only the mass.
 */
public class SparkSwerve {
  private static final double NO_STEER_FEEDFORWARD = 0.0;

  private final SparkSwerveConstants drivetrain;
  private final List<SparkModuleConstants> modules;

  /**
   * @param modules front left, front right, back left, back right
   */
  public SparkSwerve(SparkSwerveConstants drivetrain, List<SparkModuleConstants> modules) {
    this.drivetrain = drivetrain;
    this.modules = modules;
  }

  public SparkSwerveConstants drivetrain() {
    return drivetrain;
  }

  public DriveConfig driveConfig() {
    return new DriveConfig(
        moduleTranslations(),
        drivetrain.wheelRadiusMeters(),
        drivetrain.driveGearRatio(),
        drivetrain.driveCurrentAmps(),
        drivetrain.speedAt12VoltsMetersPerSec());
  }

  /**
   * One module IO per module, in the order given.
   *
   * @param signals the robot's Phoenix refresh, used only by CANcoder steer encoders
   */
  public ModuleIO[] moduleIOs(
      SparkSettings settings, PhoenixOdometryThread odometryThread, PhoenixSignals signals) {
    ModuleIO[] moduleIOs = new ModuleIO[modules.size()];
    for (int i = 0; i < moduleIOs.length; i++) {
      SparkModuleConstants module = modules.get(i);
      moduleIOs[i] =
          new ModuleIOSpark(
              module, drivetrain, steerEncoder(module, signals), settings, odometryThread);
    }
    return moduleIOs;
  }

  /** The drive motor model with the robot's mass shared over the modules. */
  public DriveMotorModel driveMotorModel(
      double robotMassKilograms, double wheelInertiaKgMetersSquared) {
    return DriveMotorModel.forRobot(
        drivetrain.drive().motor().dcMotor(),
        drivetrain.driveGearRatio(),
        drivetrain.wheelRadiusMeters(),
        robotMassKilograms,
        modules.size(),
        wheelInertiaKgMetersSquared);
  }

  /**
   * The drive gains next to the motor model, converted from per wheel radian to the per wheel
   * rotation the check works in. Call {@link DriveFeedforwardCheck#report()} once at startup: it
   * warns when kV looks like it was written per motor rotation.
   */
  public DriveFeedforwardCheck driveFeedforwardCheck(DriveMotorModel model) {
    SparkDriveGains gains = drivetrain.driveGains();
    return new DriveFeedforwardCheck(
        gains.ksVolts(),
        gains.kvVoltsPerWheelRotPerSec(),
        gains.kaVoltsPerWheelRotPerSecSq(),
        drivetrain.driveFrictionVolts(),
        model);
  }

  /** The module as maple-sim builds it, with the motors the constants name. */
  public SwerveModuleSimSpec moduleSimSpec() {
    return new SwerveModuleSimSpec(
        drivetrain.drive().motor().dcMotor(),
        drivetrain.steer().motor().dcMotor(),
        drivetrain.driveGearRatio(),
        drivetrain.steerGearRatio(),
        drivetrain.driveFrictionVolts(),
        drivetrain.steerFrictionVolts(),
        drivetrain.wheelRadiusMeters(),
        drivetrain.driveCurrentAmps(),
        SwerveModuleSimSpec.NO_SUPPLY_LIMIT,
        drivetrain.steerCurrentAmps());
  }

  /**
   * The steer PD for the sim. The sim still shapes each steer move with the library's Expo profile;
   * the real Spark steps to the target with PID only, so real steering is snappier and may
   * overshoot where the sim does not.
   */
  public SteerControlSpec steerControlSpec() {
    SparkSteerGains gains = drivetrain.steerGains();
    return new SteerControlSpec(
        new SteerGains(
            gains.kpVoltsPerRadian(),
            gains.kdVoltSecondsPerRadian(),
            NO_STEER_FEEDFORWARD,
            NO_STEER_FEEDFORWARD,
            NO_STEER_FEEDFORWARD),
        SteerExpoConstants.limitsPerRadian(drivetrain.steerGearRatio()),
        NO_STEER_FEEDFORWARD);
  }

  private SteerAbsoluteEncoder steerEncoder(SparkModuleConstants module, PhoenixSignals signals) {
    return switch (drivetrain.steerEncoder()) {
      case SPARK_DATA_PORT ->
          new DataPortSteerEncoder(
              module.encoderOffsetRotations(), drivetrain.steerEncoderInverted());
      case CANCODER ->
          new CANcoderSteerEncoder(
              module.cancoderId(),
              drivetrain.canBusName(),
              module.encoderOffsetRotations(),
              drivetrain.steerEncoderInverted(),
              signals);
    };
  }

  private Translation2d[] moduleTranslations() {
    Translation2d[] translations = new Translation2d[modules.size()];
    for (int i = 0; i < translations.length; i++) {
      translations[i] = modules.get(i).location();
    }
    return translations;
  }
}
