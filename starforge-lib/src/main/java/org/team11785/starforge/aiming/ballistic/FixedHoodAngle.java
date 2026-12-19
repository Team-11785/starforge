package org.team11785.starforge.aiming.ballistic;

/** A shooter without a moving hood: one launch angle at every distance. */
public class FixedHoodAngle implements HoodSchedule {
  private final double launchAngleRadians;

  public FixedHoodAngle(double launchAngleRadians) {
    this.launchAngleRadians = launchAngleRadians;
  }

  @Override
  public double launchAngleRadians(double distanceMeters) {
    return launchAngleRadians;
  }
}
