package org.team11785.starforge.mechanism.tunable;

import java.util.HashMap;
import java.util.Map;

/** Hands out settable numbers and keeps them by key so a test can change one. */
class SettableNumbers implements TunableNumbers {
  private final Map<String, SettableNumber> numbers = new HashMap<>();

  @Override
  public TunableNumber number(String key, double defaultValue) {
    SettableNumber number = new SettableNumber(defaultValue);
    numbers.put(key, number);
    return number;
  }

  SettableNumber get(String key) {
    return numbers.get(key);
  }
}
