package org.team11785.starforge.swerve.align;

/**
 * Feedback gains around the motion profiles.
 *
 * @param translationKp m/s per meter the robot is behind the distance profile
 * @param rotationKp rad/s per radian the robot is behind the heading profile
 * @param feedforwardFadeStartMeters inside this distance the profile's velocity is not used, so the
 *     last centimeters are feedback only and the robot does not overshoot
 * @param feedforwardFadeEndMeters beyond this the profile's velocity is used in full; in between it
 *     fades in linearly
 */
public record AlignGains(
    double translationKp,
    double rotationKp,
    double feedforwardFadeStartMeters,
    double feedforwardFadeEndMeters) {
  private static final double DEFAULT_TRANSLATION_KP = 3.0;
  private static final double DEFAULT_ROTATION_KP = 4.0;
  private static final double DEFAULT_FADE_START_METERS = 0.02;
  private static final double DEFAULT_FADE_END_METERS = 0.1;

  /** Manta's gains in sim, a starting point for a real robot. */
  public static AlignGains defaults() {
    return new AlignGains(
        DEFAULT_TRANSLATION_KP,
        DEFAULT_ROTATION_KP,
        DEFAULT_FADE_START_METERS,
        DEFAULT_FADE_END_METERS);
  }

  /** 0 near the goal, 1 far from it, linear in between. */
  public double feedforwardScale(double distanceMeters) {
    double fraction =
        (distanceMeters - feedforwardFadeStartMeters)
            / (feedforwardFadeEndMeters - feedforwardFadeStartMeters);
    return Math.max(0.0, Math.min(1.0, fraction));
  }
}
