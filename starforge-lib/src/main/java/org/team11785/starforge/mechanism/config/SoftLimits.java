package org.team11785.starforge.mechanism.config;

/** The range a mechanism may be commanded to, in mechanism units. */
public record SoftLimits(double minimum, double maximum) {
  public static final SoftLimits UNLIMITED =
      new SoftLimits(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);

  public double clamp(double goal) {
    return Math.max(minimum, Math.min(maximum, goal));
  }

  /** The voltage to apply: zero when it would push further past a limit. */
  public double limitVolts(double volts, double position) {
    boolean pushingPastMaximum = volts > 0.0 && position >= maximum;
    boolean pushingPastMinimum = volts < 0.0 && position <= minimum;
    return pushingPastMaximum || pushingPastMinimum ? 0.0 : volts;
  }

  public boolean isBounded() {
    return Double.isFinite(minimum) && Double.isFinite(maximum);
  }
}
