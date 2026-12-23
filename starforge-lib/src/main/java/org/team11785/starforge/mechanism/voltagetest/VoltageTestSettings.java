package org.team11785.starforge.mechanism.voltagetest;

/**
 * How hard and how far a voltage test pushes.
 *
 * @param rampVoltsPerSecond slow enough that a ramp crosses the travel in a few seconds
 * @param stepVolts enough to speed up clearly, not enough to need full braking
 * @param endMargin how far from each end of travel passes start and must stop, in mechanism units
 * @param brakingSeconds how long the mechanism coasts on when told to stop: a pass ends once its
 *     speed would carry it into the margin in this time
 * @param maxPassSeconds a pass that has not run out of travel ends here
 */
public record VoltageTestSettings(
    double rampVoltsPerSecond,
    double stepVolts,
    double endMargin,
    double brakingSeconds,
    double maxPassSeconds) {}
