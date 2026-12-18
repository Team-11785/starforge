package org.team11785.starforge.mechanism.sim;

/**
 * Where a simulated mechanism's hardware limit switches physically close, relative to where the
 * config says they are (the auto-set value, or the end of travel without one).
 *
 * @param reverseTriggerOffset added to the reverse switch's position, in mechanism units
 * @param forwardTriggerOffset added to the forward switch's position
 * @param hysteresis how far the mechanism must back off before a switch opens again
 */
public record SimLimitSwitchOptions(
    double reverseTriggerOffset, double forwardTriggerOffset, double hysteresis) {
  private static final double AT_CONFIGURED_POSITION = 0.0;
  private static final double SMALL_HYSTERESIS = 0.005;

  public static final SimLimitSwitchOptions AT_CONFIGURED_POSITIONS =
      new SimLimitSwitchOptions(AT_CONFIGURED_POSITION, AT_CONFIGURED_POSITION, SMALL_HYSTERESIS);
}
