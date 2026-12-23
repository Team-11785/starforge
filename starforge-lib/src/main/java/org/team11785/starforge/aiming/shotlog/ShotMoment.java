package org.team11785.starforge.aiming.shotlog;

import org.team11785.starforge.aiming.ready.AimOnTarget;
import org.team11785.starforge.aiming.ready.ShotConditions;

/** What the shooter and robot were measured doing in one loop. Refilled in place. */
public class ShotMoment {
  private double distanceMeters;
  private double flywheelRadiansPerSecond;
  private double hoodRadians;
  private double aimErrorRadians;
  private double robotSpeedMetersPerSec;

  void copyFrom(ShotConditions conditions) {
    distanceMeters = conditions.distanceMeters;
    flywheelRadiansPerSecond = conditions.flywheelRadiansPerSecond;
    hoodRadians = conditions.hoodRadians;
    aimErrorRadians = AimOnTarget.aimErrorRadians(conditions);
    robotSpeedMetersPerSec = conditions.robotSpeedMetersPerSec;
  }

  public double distanceMeters() {
    return distanceMeters;
  }

  public double flywheelRadiansPerSecond() {
    return flywheelRadiansPerSecond;
  }

  public double hoodRadians() {
    return hoodRadians;
  }

  public double aimErrorRadians() {
    return aimErrorRadians;
  }

  public double robotSpeedMetersPerSec() {
    return robotSpeedMetersPerSec;
  }
}
