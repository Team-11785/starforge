package org.team11785.starforge.aiming;

/**
 * One row of a shot map: how to make a shot from a still robot at a distance.
 *
 * @param distanceMeters horizontal, from the launcher to the target center
 * @param flywheelRadiansPerSecond the flywheel speed, at its output
 * @param hoodRadians the launch angle above the horizon (the hood or pivot goal)
 * @param timeOfFlightSeconds from leaving the launcher to reaching the target
 */
public record ShotSolution(
    double distanceMeters,
    double flywheelRadiansPerSecond,
    double hoodRadians,
    double timeOfFlightSeconds) {}
