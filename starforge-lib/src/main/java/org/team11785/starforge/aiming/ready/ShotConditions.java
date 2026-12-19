package org.team11785.starforge.aiming.ready;

/**
 * Everything the ready checks look at this loop: the wanted shot and what the mechanisms and the
 * robot are doing. Filled in place each loop.
 */
public class ShotConditions {
  public double distanceMeters;
  public double flywheelGoalRadiansPerSecond;
  public double flywheelRadiansPerSecond;
  public double hoodGoalRadians;
  public double hoodRadians;
  public double aimGoalRadians;
  public double aimRadians;
  public double robotSpeedMetersPerSec;
  public double robotAccelerationMetersPerSecSquared;
}
