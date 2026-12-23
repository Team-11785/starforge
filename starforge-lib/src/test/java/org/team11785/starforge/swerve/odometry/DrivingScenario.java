package org.team11785.starforge.swerve.odometry;

/**
 * One way to drive a robot whose sensors lie a little: wheels 1.5% off, a gyro that drifts, and a
 * camera that sometimes sees a pose a meter away.
 *
 * @param speedMetersPerSecond peak speed of the figure it drives; 0 parks it
 * @param spins whether it turns while driving
 * @param shovedAtSeconds when a defender shoves it sideways and twists it, or NaN
 * @param cameraLatenciesSeconds one camera per entry
 * @param badFrameChance how often a frame is a meter off
 */
record DrivingScenario(
    String name,
    double speedMetersPerSecond,
    boolean spins,
    double shovedAtSeconds,
    double tagDistanceMeters,
    double[] cameraLatenciesSeconds,
    double badFrameChance) {}
