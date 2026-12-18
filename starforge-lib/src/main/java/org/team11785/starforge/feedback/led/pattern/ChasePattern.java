package org.team11785.starforge.feedback.led.pattern;

/** Groups of {@code litLength} lit LEDs every {@code spacing} LEDs, moving along the strip. */
public final class ChasePattern implements LedPattern {
  private final int color;
  private final int backgroundColor;
  private final int litLength;
  private final int spacing;
  private final double ledsPerSecond;

  public ChasePattern(
      int color, int backgroundColor, int litLength, int spacing, double ledsPerSecond) {
    if (litLength <= 0 || spacing < litLength) {
      throw new IllegalArgumentException(
          "need 0 < litLength <= spacing, got " + litLength + " and " + spacing);
    }
    this.color = color;
    this.backgroundColor = backgroundColor;
    this.litLength = litLength;
    this.spacing = spacing;
    this.ledsPerSecond = ledsPerSecond;
  }

  public int color() {
    return color;
  }

  public int backgroundColor() {
    return backgroundColor;
  }

  public int litLength() {
    return litLength;
  }

  public double ledsPerSecond() {
    return ledsPerSecond;
  }

  @Override
  public void render(LedPixels pixels, int firstIndex, int length, double secondsInState) {
    int offset = (int) Math.floor(secondsInState * ledsPerSecond);
    for (int position = 0; position < length; position++) {
      pixels.set(firstIndex + position, isLit(position, offset) ? color : backgroundColor);
    }
  }

  private boolean isLit(int position, int offset) {
    return Math.floorMod(position - offset, spacing) < litLength;
  }

  @Override
  public void accept(LedPatternVisitor visitor) {
    visitor.visitChase(this);
  }
}
