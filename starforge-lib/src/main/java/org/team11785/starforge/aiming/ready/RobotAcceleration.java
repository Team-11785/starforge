package org.team11785.starforge.aiming.ready;

/** The robot's linear acceleration from the change in its field velocity between loops. */
public class RobotAcceleration {
  private static final double STILL = 0.0;

  private double lastVx = STILL;
  private double lastVy = STILL;
  private boolean seenOne = false;

  /**
   * @return the acceleration magnitude in m/s², 0 on the first call
   */
  public double update(double vxMetersPerSec, double vyMetersPerSec, double dtSeconds) {
    double acceleration =
        seenOne ? Math.hypot(vxMetersPerSec - lastVx, vyMetersPerSec - lastVy) / dtSeconds : STILL;
    lastVx = vxMetersPerSec;
    lastVy = vyMetersPerSec;
    seenOne = true;
    return acceleration;
  }
}
