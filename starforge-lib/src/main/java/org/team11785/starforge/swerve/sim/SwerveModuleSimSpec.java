package org.team11785.starforge.swerve.sim;

import edu.wpi.first.math.system.plant.DCMotor;

/**
 * One swerve module as the physics sim builds it. Every module is built the same.
 *
 * @param driveMotor one drive motor, e.g. {@code DCMotor.getKrakenX60(1)}
 * @param steerMotor one steer motor
 * @param driveFrictionVolts also the sim drive loop's kS
 * @param driveCurrentLimitAmps the drive stator limit, usually the slip current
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
    double steerCurrentLimitAmps) {}
