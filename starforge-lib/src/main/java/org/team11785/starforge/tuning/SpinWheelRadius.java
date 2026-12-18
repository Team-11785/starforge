package org.team11785.starforge.tuning;

/**
 * Wheel radius from spinning in place: the wheels roll along a circle of the drive base radius, so
 * radius = robot turn * drive base radius / wheel turn.
 */
public final class SpinWheelRadius {
  private SpinWheelRadius() {}

  /** The average absolute change of each wheel's position, in radians. */
  public static double averageWheelDeltaRadians(double[] startRadians, double[] endRadians) {
    double wheelDelta = 0.0;
    for (int i = 0; i < startRadians.length; i++) {
      wheelDelta += Math.abs(endRadians[i] - startRadians[i]) / startRadians.length;
    }
    return wheelDelta;
  }

  public static double wheelRadiusMeters(
      double robotTurnRadians, double driveBaseRadiusMeters, double wheelDeltaRadians) {
    return robotTurnRadians * driveBaseRadiusMeters / wheelDeltaRadians;
  }
}
