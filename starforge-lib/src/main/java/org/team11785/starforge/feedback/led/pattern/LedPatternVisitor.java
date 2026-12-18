package org.team11785.starforge.feedback.led.pattern;

/** One method per built-in pattern, so a device can translate them without {@code instanceof}. */
public interface LedPatternVisitor {
  void visitSolid(SolidPattern pattern);

  void visitBlink(BlinkPattern pattern);

  void visitBreathe(BreathePattern pattern);

  void visitChase(ChasePattern pattern);

  void visitProgressBar(ProgressBarPattern pattern);

  /** Any other pattern: the device shows the rendered pixels. */
  void visitRendered(LedPattern pattern);
}
