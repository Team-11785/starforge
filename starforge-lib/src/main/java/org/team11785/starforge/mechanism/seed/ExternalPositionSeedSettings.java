package org.team11785.starforge.mechanism.seed;

/**
 * When to trust the external sensor over the motor encoder, in mechanism units.
 *
 * @param stillSpeed below this speed the mechanism counts as still (m/s or rad/s)
 * @param stillLoops loops in a row it must be still before a reseed
 * @param reseedThreshold a still disagreement larger than this is corrected
 * @param skipAlertThreshold a disagreement larger than this while moving raises the skip alert;
 *     keep it above speed × the sensor's latency (one loop, 20 ms) so a fast move is not a skip
 */
public record ExternalPositionSeedSettings(
    double stillSpeed, int stillLoops, double reseedThreshold, double skipAlertThreshold) {}
