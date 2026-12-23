package org.team11785.starforge.swerve.align;

import org.wpilib.math.util.UnitConversions;

/**
 * How close is "there", and for how long it has to stay there before it counts.
 *
 * @param debounceSeconds the robot must stay inside both tolerances this long, so passing through
 *     the goal at speed does not count
 */
public record AlignTolerance(
    double translationMeters, double rotationRadians, double debounceSeconds) {
  private static final double DEFAULT_TRANSLATION_METERS = 0.02;
  private static final double DEFAULT_ROTATION_DEGREES = 1.5;
  private static final double DEFAULT_DEBOUNCE_SECONDS = 0.1;

  public static AlignTolerance defaults() {
    return new AlignTolerance(
        DEFAULT_TRANSLATION_METERS,
        UnitConversions.degreesToRadians(DEFAULT_ROTATION_DEGREES),
        DEFAULT_DEBOUNCE_SECONDS);
  }

  public boolean isWithin(double distanceMeters, double headingErrorRadians) {
    return distanceMeters <= translationMeters && Math.abs(headingErrorRadians) <= rotationRadians;
  }
}
