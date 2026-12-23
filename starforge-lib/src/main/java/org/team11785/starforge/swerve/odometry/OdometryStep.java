package org.team11785.starforge.swerve.odometry;

/**
 * What one odometry sample says happened since the last one.
 *
 * @param slippedMeters how far the wheels slid, from the wheels and the heading source disagreeing
 *     about the turn
 */
public record OdometryStep(
    double seconds, double drivenMeters, double turnedRadians, double slippedMeters) {}
