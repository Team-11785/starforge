package org.team11785.starforge.sensor;

/** Rounds a reading to the nearest whole count, the way an encoder with finite resolution does. */
public final class Quantizer {
  private Quantizer() {}

  /**
   * @param countsPerUnit counts per unit of the reading; 0 or less leaves it unrounded
   */
  public static double toCounts(double value, double countsPerUnit) {
    if (countsPerUnit <= 0.0) {
      return value;
    }
    return Math.round(value * countsPerUnit) / countsPerUnit;
  }
}
