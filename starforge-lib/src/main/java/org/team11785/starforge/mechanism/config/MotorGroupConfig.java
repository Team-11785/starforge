package org.team11785.starforge.mechanism.config;

/**
 * Everything about a mechanism's motors that is not a gain: where they are, what drives the output,
 * which way is positive, what happens when idle, their current limits and what the closed loop
 * commands.
 */
public record MotorGroupConfig(
    CanMotorIds ids,
    Gearbox gearbox,
    boolean leaderInverted,
    boolean brakeWhenIdle,
    CurrentLimits currentLimits,
    ControlOutput output) {

  /** A group whose closed loop commands volts. */
  public MotorGroupConfig(
      CanMotorIds ids,
      Gearbox gearbox,
      boolean leaderInverted,
      boolean brakeWhenIdle,
      CurrentLimits currentLimits) {
    this(ids, gearbox, leaderInverted, brakeWhenIdle, currentLimits, ControlOutput.VOLTAGE);
  }
}
