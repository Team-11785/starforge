package org.team11785.starforge.feedback.led.pattern;

/** Every LED one color. */
public final class SolidPattern implements LedPattern {
  private final int color;

  public SolidPattern(int color) {
    this.color = color;
  }

  public int color() {
    return color;
  }

  @Override
  public void render(LedPixels pixels, int firstIndex, int length, double secondsInState) {
    pixels.fill(firstIndex, length, color);
  }

  @Override
  public void accept(LedPatternVisitor visitor) {
    visitor.visitSolid(this);
  }
}
