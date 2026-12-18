package org.team11785.starforge.feedback.led.pattern;

/**
 * Fades from off to full and back once per period. The brightness steps are precomputed, so
 * rendering is a table lookup.
 */
public final class BreathePattern implements LedPattern {
  private static final int BRIGHTNESS_STEPS = 64;
  private static final double FULL_TURN_RADIANS = 2 * Math.PI;

  private final int color;
  private final double periodSeconds;
  private final int[] colorByStep = new int[BRIGHTNESS_STEPS];

  public BreathePattern(int color, double periodSeconds) {
    if (periodSeconds <= 0) {
      throw new IllegalArgumentException("periodSeconds must be positive: " + periodSeconds);
    }
    this.color = color;
    this.periodSeconds = periodSeconds;
    fillBrightnessTable();
  }

  public int color() {
    return color;
  }

  public double periodSeconds() {
    return periodSeconds;
  }

  @Override
  public void render(LedPixels pixels, int firstIndex, int length, double secondsInState) {
    pixels.fill(firstIndex, length, colorAt(secondsInState));
  }

  public int colorAt(double secondsInState) {
    double phase = PatternTime.phase(secondsInState, periodSeconds);
    return colorByStep[(int) (phase * BRIGHTNESS_STEPS)];
  }

  @Override
  public void accept(LedPatternVisitor visitor) {
    visitor.visitBreathe(this);
  }

  private void fillBrightnessTable() {
    for (int step = 0; step < BRIGHTNESS_STEPS; step++) {
      double phase = (double) step / BRIGHTNESS_STEPS;
      colorByStep[step] = RgbColor.scaled(color, brightnessAtPhase(phase));
    }
  }

  private static double brightnessAtPhase(double phase) {
    return (1 - Math.cos(FULL_TURN_RADIANS * phase)) / 2;
  }
}
