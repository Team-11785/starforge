package org.team11785.starforge.vision;

/** A yaw rate the test sets by hand. */
public class FakeYawRate implements YawRateSource {
  private double radPerSec;

  public void set(double rateRadPerSec) {
    radPerSec = rateRadPerSec;
  }

  @Override
  public double yawRateRadPerSec() {
    return radPerSec;
  }
}
