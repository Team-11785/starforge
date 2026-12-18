package org.team11785.starforge.tuning;

/**
 * Drive feedforward found by a voltage ramp.
 *
 * @param kS volts needed to start moving
 * @param kV volts per rotation per second
 */
public record FeedforwardGains(double kS, double kV) {}
