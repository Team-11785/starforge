package org.team11785.starforge.swerve.io.rev;

import org.team11785.starforge.hardware.rev.SparkConfigFactory;
import org.team11785.starforge.hardware.rev.SparkConfigTarget;
import org.team11785.starforge.hardware.rev.SparkHardware;
import org.team11785.starforge.hardware.rev.SparkSettings;
import org.team11785.starforge.hardware.rev.SparkSignalPeriods;
import org.team11785.starforge.hardware.rev.SparkUnits;
import org.team11785.starforge.mechanism.config.MechanismUnits;

/**
 * Writes a Spark module's drive and steer configuration in wheel and module radians. The drive
 * encoder's conversion factor is {@code 2π / driveGearRatio}: the Spark counts wheel radians, so
 * the drive gains are per wheel radian and must never be per motor rotation (the bug that bit the
 * CTRE drive twice; {@code DriveFeedforwardCheck} flags it).
 */
public final class SparkSwerveConfigFactory {
  private static final double RADIANS_PER_ROTATION = 2.0 * Math.PI;
  private static final int ONLY_SLOT = 0;
  private static final double NONE = 0.0;
  private static final boolean BRAKE = true;

  private SparkSwerveConfigFactory() {}

  public static void drive(
      SparkConfigTarget target,
      SparkSwerveConstants drivetrain,
      SparkModuleConstants module,
      SparkSettings settings,
      double odometryHz) {
    SparkUnits units = wheelUnits(drivetrain.driveGearRatio(), settings);
    SparkDriveGains gains = drivetrain.driveGains();
    target.motorOutput(module.driveInverted(), BRAKE);
    common(target, drivetrain.drive(), drivetrain.driveCurrentAmps(), units, settings, odometryHz);
    target.pid(ONLY_SLOT, units.proportionalGain(gains.kpVoltsPerRadPerSec()), NONE);
    target.feedforward(
        ONLY_SLOT, gains.ksVolts(), gains.kvVoltsPerRadPerSec(), gains.kaVoltsPerRadPerSecSq());
  }

  /** The steer Spark on module radians in (-π, π], wrapping so it always turns the short way. */
  public static void steer(
      SparkConfigTarget target,
      SparkSwerveConstants drivetrain,
      SparkSettings settings,
      double odometryHz) {
    SparkUnits units = wheelUnits(drivetrain.steerGearRatio(), settings);
    SparkSteerGains gains = drivetrain.steerGains();
    target.motorOutput(drivetrain.steerMotorInverted(), BRAKE);
    common(target, drivetrain.steer(), drivetrain.steerCurrentAmps(), units, settings, odometryHz);
    target.pid(
        ONLY_SLOT,
        units.proportionalGain(gains.kpVoltsPerRadian()),
        units.derivativeGain(gains.kdVoltSecondsPerRadian()));
    target.feedforward(ONLY_SLOT, NONE, NONE, NONE);
    target.positionWrapping(-Math.PI, Math.PI);
  }

  /** Radians of the output (wheel or module) per motor rotation, for a gear ratio. */
  public static SparkUnits wheelUnits(double gearRatio, SparkSettings settings) {
    return new SparkUnits(
        new MechanismUnits(gearRatio, RADIANS_PER_ROTATION), settings.nominalVolts());
  }

  private static void common(
      SparkConfigTarget target,
      SparkHardware hardware,
      double currentAmps,
      SparkUnits units,
      SparkSettings settings,
      double odometryHz) {
    target.smartCurrentLimit((int) Math.round(currentAmps));
    target.voltageCompensation(settings.nominalVolts());
    target.motorEncoderFactors(units.positionFactor(), units.velocityFactor());
    target.motorEncoderFilter(
        hardware.motor().hallSensor(),
        SparkConfigFactory.ENCODER_MEASUREMENT_PERIOD_MS,
        SparkConfigFactory.ENCODER_AVERAGE_DEPTH);
    SparkSignalPeriods periods = settings.signals().atOdometryRate(odometryHz);
    target.signalPeriods(periods);
  }
}
