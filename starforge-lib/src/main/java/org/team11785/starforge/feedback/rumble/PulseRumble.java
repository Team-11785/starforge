package org.team11785.starforge.feedback.rumble;

/** {@code pulseCount} pulses of {@code onSeconds}, {@code offSeconds} apart, then done. */
public final class PulseRumble implements RumblePattern {
  private final double strength;
  private final double onSeconds;
  private final double periodSeconds;
  private final double totalSeconds;

  public PulseRumble(double strength, double onSeconds, double offSeconds, int pulseCount) {
    if (onSeconds <= 0 || offSeconds < 0 || pulseCount <= 0) {
      throw new IllegalArgumentException("need onSeconds > 0, offSeconds >= 0, pulseCount > 0");
    }
    this.strength = strength;
    this.onSeconds = onSeconds;
    this.periodSeconds = onSeconds + offSeconds;
    this.totalSeconds = periodSeconds * (pulseCount - 1) + onSeconds;
  }

  public double totalSeconds() {
    return totalSeconds;
  }

  @Override
  public double strengthAt(double secondsInState) {
    if (secondsInState < 0 || isFinishedAt(secondsInState)) {
      return 0;
    }
    double intoPulse = secondsInState % periodSeconds;
    return intoPulse < onSeconds ? strength : 0;
  }

  @Override
  public boolean isFinishedAt(double secondsInState) {
    return secondsInState >= totalSeconds;
  }
}
