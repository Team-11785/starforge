package org.team11785.starforge.feedback.led.io;

/**
 * Starforge pattern timing in CANdle frame rates. A strobe frame toggles the LEDs, a fade frame
 * changes brightness by 1 %, a Larson frame moves the light one LED (Phoenix 6 Javadoc).
 */
final class CandleAnimationRates {
  private static final double STROBE_FRAMES_PER_PERIOD = 2;
  private static final double FADE_FRAMES_PER_PERIOD = 200;
  private static final double STROBE_MIN_HZ = 1;
  private static final double STROBE_MAX_HZ = 500;
  private static final double ANIMATION_MIN_HZ = 2;
  private static final double ANIMATION_MAX_HZ = 1000;
  private static final int LARSON_MAX_SIZE = 15;

  private CandleAnimationRates() {}

  static double strobeFrameRate(double periodSeconds) {
    return clamp(STROBE_FRAMES_PER_PERIOD / periodSeconds, STROBE_MIN_HZ, STROBE_MAX_HZ);
  }

  static double fadeFrameRate(double periodSeconds) {
    return clamp(FADE_FRAMES_PER_PERIOD / periodSeconds, ANIMATION_MIN_HZ, ANIMATION_MAX_HZ);
  }

  static double larsonFrameRate(double ledsPerSecond) {
    return clamp(Math.abs(ledsPerSecond), ANIMATION_MIN_HZ, ANIMATION_MAX_HZ);
  }

  static int larsonSize(int litLength) {
    return Math.max(1, Math.min(LARSON_MAX_SIZE, litLength));
  }

  private static double clamp(double value, double min, double max) {
    return Math.max(min, Math.min(max, value));
  }
}
