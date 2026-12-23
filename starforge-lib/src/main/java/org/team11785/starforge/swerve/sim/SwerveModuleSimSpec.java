package org.team11785.starforge.swerve.sim;

import org.wpilib.math.system.DCMotor;

/**
 * One swerve module as the physics sim builds it. Every module is built the same.
 *
 * @param driveMotor one drive motor, e.g. {@code DCMotor.getKrakenX60(1)}
 * @param steerMotor one steer motor
 * @param driveFrictionVolts also the sim drive loop's kS
 * @param driveCurrentLimitAmps the drive stator limit, usually the slip current
 * @param driveSupplyLimitAmps what one drive motor may draw from the battery; {@link
 *     #NO_SUPPLY_LIMIT} for a controller without one
 */
public record SwerveModuleSimSpec(
    DCMotor driveMotor,
    DCMotor steerMotor,
    double driveGearRatio,
    double steerGearRatio,
    double driveFrictionVolts,
    double steerFrictionVolts,
    double wheelRadiusMeters,
    double driveCurrentLimitAmps,
    double driveSupplyLimitAmps,
    double steerCurrentLimitAmps) {
  public static final double NO_SUPPLY_LIMIT = Double.POSITIVE_INFINITY;
}
