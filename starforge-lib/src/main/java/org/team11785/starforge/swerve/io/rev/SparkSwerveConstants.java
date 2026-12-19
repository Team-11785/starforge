package org.team11785.starforge.swerve.io.rev;

import org.team11785.starforge.hardware.rev.SparkHardware;

/**
 * Everything shared by the modules of a Spark swerve, the counterpart of the per-drivetrain values
 * in a Tuner X {@code TunerConstants}. Every module is assumed to be built the same.
 *
 * @param driveGearRatio drive motor rotations per wheel rotation
 * @param steerGearRatio steer motor rotations per module rotation
 * @param driveCurrentAmps the drive smart current limit, also the slip current
 * @param steerMotorInverted whether the steer motor turns the module clockwise for positive output
 *     (MAXSwerve: true)
 * @param steerEncoderInverted whether the absolute encoder counts clockwise (MAXSwerve: true)
 * @param canBusName the CANcoders' bus, ignored with data-port encoders
 * @param driveFrictionVolts the sim's drive friction, compared with drive kS at startup
 */
public record SparkSwerveConstants(
    SparkHardware drive,
    SparkHardware steer,
    double driveGearRatio,
    double steerGearRatio,
    double wheelRadiusMeters,
    double driveCurrentAmps,
    double steerCurrentAmps,
    SparkDriveGains driveGains,
    SparkSteerGains steerGains,
    boolean steerMotorInverted,
    SteerEncoderType steerEncoder,
    boolean steerEncoderInverted,
    String canBusName,
    double speedAt12VoltsMetersPerSec,
    double driveFrictionVolts,
    double steerFrictionVolts) {}
