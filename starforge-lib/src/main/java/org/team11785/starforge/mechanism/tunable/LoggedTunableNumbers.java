package org.team11785.starforge.mechanism.tunable;

/** Dashboard numbers through AdvantageKit, for tuning sessions. */
public class LoggedTunableNumbers implements TunableNumbers {
  @Override
  public TunableNumber number(String key, double defaultValue) {
    return new LoggedTunableNumber(key, defaultValue);
  }
}
