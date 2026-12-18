package org.team11785.starforge.feedback.led.pattern;

/** The first {@code fraction} of the segment in the fill color, the rest in the empty color. */
public final class ProgressBarPattern implements LedPattern {
  private final int fillColor;
  private final int emptyColor;
  private final ProgressSource progress;

  public ProgressBarPattern(int fillColor, int emptyColor, ProgressSource progress) {
    this.fillColor = fillColor;
    this.emptyColor = emptyColor;
    this.progress = progress;
  }

  public int fillColor() {
    return fillColor;
  }

  public int emptyColor() {
    return emptyColor;
  }

  /** How many of {@code length} LEDs are filled right now. */
  public int filledCount(int length) {
    double clamped = Math.max(0.0, Math.min(1.0, progress.fraction()));
    return (int) Math.round(clamped * length);
  }

  @Override
  public void render(LedPixels pixels, int firstIndex, int length, double secondsInState) {
    int filled = filledCount(length);
    pixels.fill(firstIndex, filled, fillColor);
    pixels.fill(firstIndex + filled, length - filled, emptyColor);
  }

  @Override
  public void accept(LedPatternVisitor visitor) {
    visitor.visitProgressBar(this);
  }
}
