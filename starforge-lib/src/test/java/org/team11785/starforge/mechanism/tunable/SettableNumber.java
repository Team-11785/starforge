package org.team11785.starforge.mechanism.tunable;

/** A tunable number a test changes by hand, standing in for the dashboard. */
class SettableNumber implements TunableNumber {
  private double value;

  SettableNumber(double value) {
    this.value = value;
  }

  void set(double newValue) {
    value = newValue;
  }

  @Override
  public double get() {
    return value;
  }
}
