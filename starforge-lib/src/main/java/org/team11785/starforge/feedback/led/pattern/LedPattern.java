package org.team11785.starforge.feedback.led.pattern;

/** How a state lights its LEDs. Implementations must not allocate in {@link #render}. */
public interface LedPattern {
  void render(LedPixels pixels, int firstIndex, int length, double secondsInState);

  /** Lets a device with built-in animations (the CANdle) run this pattern itself. */
  void accept(LedPatternVisitor visitor);
}
