package org.team11785.starforge.hardware.phoenix;

/** A mechanism with a single motor. Reports as connected so it never raises an alert. */
public class NoFollower implements FollowerMotor {
  @Override
  public boolean connected() {
    return true;
  }

  @Override
  public double statorCurrentAmps() {
    return 0.0;
  }

  @Override
  public double temperatureCelsius() {
    return 0.0;
  }
}
