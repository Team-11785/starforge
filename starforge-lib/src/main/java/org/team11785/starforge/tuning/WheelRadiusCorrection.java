package org.team11785.starforge.tuning;

/**
 * Corrects the wheel radius from a straight run: odometry distance is proportional to the radius,
 * so the right radius scales by how far the robot really went.
 */
public final class WheelRadiusCorrection {
  private WheelRadiusCorrection() {}

  /**
   * @return the corrected radius, or the current radius until both distances are positive
   */
  public static double correctedRadiusMeters(
      double currentRadiusMeters, double odometryDistanceMeters, double measuredDistanceMeters) {
    if (odometryDistanceMeters <= 0.0 || measuredDistanceMeters <= 0.0) {
      return currentRadiusMeters;
    }
    return currentRadiusMeters * measuredDistanceMeters / odometryDistanceMeters;
  }
}
