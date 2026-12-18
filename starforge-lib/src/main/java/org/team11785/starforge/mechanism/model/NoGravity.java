package org.team11785.starforge.mechanism.model;

/** Flywheels and rollers: gravity does not load the motor. */
public class NoGravity implements GravityLoad {
  @Override
  public double kGScale(double position) {
    return 0.0;
  }
}
