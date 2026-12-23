package org.team11785.starforge.feedback.led.pattern;

import org.wpilib.hardware.led.LEDPattern;

/**
 * Any WPILib {@link LEDPattern} (rainbow, gradient, scroll) as a Starforge pattern. WPILib's
 * patterns read {@code RobotController} time rather than the state's time, many allocate a lambda
 * per call, and they need the HAL, so they run on the robot or in robot sim but not in plain JUnit.
 */
public final class WpilibLedPattern implements LedPattern {
  private final LEDPattern pattern;
  private final PixelRangeView view = new PixelRangeView();

  public WpilibLedPattern(LEDPattern pattern) {
    this.pattern = pattern;
  }

  @Override
  public void render(LedPixels pixels, int firstIndex, int length, double secondsInState) {
    view.aim(pixels, firstIndex, length);
    pattern.applyTo(view, view);
  }

  @Override
  public void accept(LedPatternVisitor visitor) {
    visitor.visitRendered(this);
  }
}
