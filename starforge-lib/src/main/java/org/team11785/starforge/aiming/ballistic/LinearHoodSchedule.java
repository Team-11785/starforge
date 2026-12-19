package org.team11785.starforge.aiming.ballistic;

/**
 * A hood that flattens with distance: steep up close so the piece drops into the target, flatter
 * far away to save exit speed. Linear between two distances, held outside them.
 */
public class LinearHoodSchedule implements HoodSchedule {
  private static final double AT_NEAR = 0.0;
  private static final double AT_FAR = 1.0;

  private final double nearMeters;
  private final double nearAngleRadians;
  private final double farMeters;
  private final double farAngleRadians;

  public LinearHoodSchedule(
      double nearMeters, double nearAngleRadians, double farMeters, double farAngleRadians) {
    this.nearMeters = nearMeters;
    this.nearAngleRadians = nearAngleRadians;
    this.farMeters = farMeters;
    this.farAngleRadians = farAngleRadians;
  }

  @Override
  public double launchAngleRadians(double distanceMeters) {
    double fraction = (distanceMeters - nearMeters) / (farMeters - nearMeters);
    double clamped = Math.max(AT_NEAR, Math.min(AT_FAR, fraction));
    return nearAngleRadians + clamped * (farAngleRadians - nearAngleRadians);
  }
}
