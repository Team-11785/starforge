package org.team11785.starforge.mechanism.homing;

/**
 * How to home against a hard stop, in the mechanism's units.
 *
 * @param volts the slow drive toward the stop (negative for a stop at the bottom)
 * @param stallAmps stator current per motor above which the mechanism counts as pushing the stop
 * @param stallSpeed speed below which it counts as stopped (m/s or rad/s)
 * @param stallLoops how many loops in a row both must hold
 * @param stopPosition what the encoder is set to at the stop (m or rad)
 */
public record HomingSettings(
    double volts, double stallAmps, double stallSpeed, int stallLoops, double stopPosition) {}
