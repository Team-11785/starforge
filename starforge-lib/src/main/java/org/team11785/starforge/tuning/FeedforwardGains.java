package org.team11785.starforge.tuning;

/**
 * Feedforward found by a voltage ramp, in the units of the velocities it was fitted to. Like the
 * rest of Starforge, use radians per second for anything that turns (so kV is volts per rad/s) and
 * meters per second for linear motion.
 *
 * @param kS volts needed to start moving
 * @param kV volts per unit/s: per rad/s for a wheel or roller, per m/s for linear motion
 */
public record FeedforwardGains(double kS, double kV) {}
