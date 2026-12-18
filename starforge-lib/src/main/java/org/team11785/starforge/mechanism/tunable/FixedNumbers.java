package org.team11785.starforge.mechanism.tunable;

/** Numbers that keep their defaults, for competition and tests. */
public class FixedNumbers implements TunableNumbers {
  @Override
  public TunableNumber number(String key, double defaultValue) {
    return new FixedNumber(defaultValue);
  }
}
