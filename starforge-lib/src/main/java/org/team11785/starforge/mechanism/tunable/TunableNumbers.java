package org.team11785.starforge.mechanism.tunable;

/** Makes the numbers a tunable group is built from: logged dashboard numbers or fixed ones. */
public interface TunableNumbers {
  TunableNumber number(String key, double defaultValue);
}
