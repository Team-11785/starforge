package org.team11785.starforge.mechanism.config;

/**
 * Closed-loop and feedforward gains in mechanism units (meters for an elevator, radians for
 * anything that rotates).
 *
 * @param kP volts per unit of position error (per unit/s of velocity error for velocity control)
 * @param kD volts per unit/s of velocity error in position control
 * @param kS volts to overcome friction, applied in the direction of motion
 * @param kG volts to hold the mechanism against gravity (at horizontal for an arm)
 * @param kV volts per unit/s
 * @param kA volts per unit/s²
 */
public record MechanismGains(double kP, double kD, double kS, double kG, double kV, double kA) {}
