package org.team11785.starforge.aiming.ready;

/**
 * The standard ready checks' limits.
 *
 * @param flywheelToleranceRadiansPerSecond how close to the shot's speed
 * @param hoodToleranceRadians how close to the shot's angle
 * @param usableTargetFraction how much of the target's radius the aim may use, 0 to 1
 * @param minimumAimToleranceRadians the aim tolerance never gets tighter than this
 * @param maxRobotSpeedMetersPerSec faster than this, no shot
 * @param maxRobotAccelerationMetersPerSecSquared harder than this, no shot
 * @param debounceSeconds how long every check must pass before the gate opens
 */
public record ReadyGateSettings(
    double flywheelToleranceRadiansPerSecond,
    double hoodToleranceRadians,
    double usableTargetFraction,
    double minimumAimToleranceRadians,
    double maxRobotSpeedMetersPerSec,
    double maxRobotAccelerationMetersPerSecSquared,
    double debounceSeconds) {}
