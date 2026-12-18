package org.team11785.starforge.mechanism.tunable;

/** A number that never changes: what competition code uses. */
public class FixedNumber implements TunableNumber {
  private final double value;

  public FixedNumber(double value) {
    this.value = value;
  }

  @Override
  public double get() {
    return value;
  }
}
