package org.team11785.starforge.heading;

/**
 * Decides whether a T265 reading can be used as the robot's heading. A reading counts only when it
 * is recent and the camera is still tracking.
 */
public final class T265Trust {
  /** The bridge publishes at the camera's ~200 Hz; a gap this long means it stopped. */
  public static final double MAX_AGE_SECONDS = 0.15;

  /** The T265 reports 0 when tracking has failed, then 1 (low) to 3 (high). */
  public static final long MIN_CONFIDENCE = 1;

  private T265Trust() {}

  public static boolean isTrusted(double ageSeconds, long confidence) {
    return isFresh(ageSeconds) && confidence >= MIN_CONFIDENCE;
  }

  private static boolean isFresh(double ageSeconds) {
    return ageSeconds >= 0.0 && ageSeconds <= MAX_AGE_SECONDS;
  }
}
