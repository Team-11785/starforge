package org.team11785.starforge.mechanism.config;

/**
 * Current limits applied to each motor of a mechanism.
 *
 * @param statorAmpsPerMotor the limit on motor (torque) current
 * @param supplyAmpsPerMotor the limit on current drawn from the battery
 */
public record CurrentLimits(double statorAmpsPerMotor, double supplyAmpsPerMotor) {}
