package org.team11785.starforge.mechanism.homing;

/**
 * A mechanism is stalled once its current has stayed above a threshold at near-zero speed for
 * several loops in a row. The speed condition ignores the current spike when the motor starts.
 */
public class StallDetector {
  private final double thresholdAmps;
  private final double stallSpeed;
  private final int loopsRequired;
  private int loopsStalled = 0;

  public StallDetector(double thresholdAmps, double stallSpeed, int loopsRequired) {
    this.thresholdAmps = thresholdAmps;
    this.stallSpeed = stallSpeed;
    this.loopsRequired = loopsRequired;
  }

  public void reset() {
    loopsStalled = 0;
  }

  /** Adds one loop's reading; true once the stall has lasted long enough. */
  public boolean update(double statorCurrentAmps, double speed) {
    boolean stalled = Math.abs(statorCurrentAmps) > thresholdAmps && Math.abs(speed) < stallSpeed;
    loopsStalled = stalled ? loopsStalled + 1 : 0;
    return loopsStalled >= loopsRequired;
  }
}
