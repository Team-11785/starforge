package org.team11785.starforge.swerve.steer;

/**
 * The steer control the real Talons run, in the sim's per-radian units, so the sim steers with the
 * same gains and profile.
 *
 * @param configuredKvVoltsPerRotPerSec the Slot0 kV as configured, printed next to the motor
 *     model's
 */
public record SteerControlSpec(
    SteerGains gains, SteerExpoLimits expoLimits, double configuredKvVoltsPerRotPerSec) {}
