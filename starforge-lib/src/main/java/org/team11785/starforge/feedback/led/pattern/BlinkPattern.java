package org.team11785.starforge.feedback.led.pattern;

/** On for the first half of each period, off for the second. Starts on. */
public final class BlinkPattern implements LedPattern {
  private static final double ON_FRACTION = 0.5;

  private final int onColor;
  private final int offColor;
  private final double periodSeconds;

  public BlinkPattern(int onColor, int offColor, double periodSeconds) {
    if (periodSeconds <= 0) {
      throw new IllegalArgumentException("periodSeconds must be positive: " + periodSeconds);
    }
    this.onColor = onColor;
    this.offColor = offColor;
    this.periodSeconds = periodSeconds;
  }

  public int onColor() {
    return onColor;
  }

  public int offColor() {
    return offColor;
  }

  public double periodSeconds() {
    return periodSeconds;
  }

  @Override
  public void render(LedPixels pixels, int firstIndex, int length, double secondsInState) {
    pixels.fill(firstIndex, length, isOnAt(secondsInState) ? onColor : offColor);
  }

  public boolean isOnAt(double secondsInState) {
    return PatternTime.phase(secondsInState, periodSeconds) < ON_FRACTION;
  }

  @Override
  public void accept(LedPatternVisitor visitor) {
    visitor.visitBlink(this);
  }
}
