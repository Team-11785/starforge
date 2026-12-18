package org.team11785.starforge.mechanism.config;

/**
 * Motion Magic limits in mechanism units. An exponential profile takes its shape from the kV and kA
 * gains and uses the cruise velocity as a cap.
 *
 * @param cruiseVelocity units/s
 * @param acceleration units/s²
 * @param jerk units/s³, 0 for none (the simulation ignores jerk)
 */
public record MotionConstraints(
    double cruiseVelocity, double acceleration, double jerk, ProfileShape shape) {}
