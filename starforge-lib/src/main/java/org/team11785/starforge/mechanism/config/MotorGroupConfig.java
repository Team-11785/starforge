package org.team11785.starforge.mechanism.config;

/**
 * Everything about a mechanism's motors that is not control: where they are, what drives the
 * output, which way is positive, what happens when idle, and their current limits.
 */
public record MotorGroupConfig(
    CanMotorIds ids,
    Gearbox gearbox,
    boolean leaderInverted,
    boolean brakeWhenIdle,
    CurrentLimits currentLimits) {}
