package org.team11785.starforge.mechanism.tunable;

/**
 * A fixed set of tunable numbers that remembers their last values, so a change is seen once and
 * checking costs no allocation.
 */
public class TunableValues {
  private final TunableNumber[] numbers;
  private final double[] values;

  public TunableValues(TunableNumber... numbers) {
    this.numbers = numbers.clone();
    values = new double[numbers.length];
    for (int index = 0; index < numbers.length; index++) {
      values[index] = numbers[index].get();
    }
  }

  /** Reads every number; true if any differs from the last read. */
  public boolean refresh() {
    boolean changed = false;
    for (int index = 0; index < numbers.length; index++) {
      double value = numbers[index].get();
      if (Double.compare(value, values[index]) != 0) {
        values[index] = value;
        changed = true;
      }
    }
    return changed;
  }

  public double value(int index) {
    return values[index];
  }
}
