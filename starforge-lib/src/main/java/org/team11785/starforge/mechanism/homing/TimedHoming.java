package org.team11785.starforge.mechanism.homing;

/**
 * {@link HardStopHoming} with a deadline, so a missing or broken stop cannot drive forever. The
 * caller passes the time in seconds, which keeps it free of the robot clock and testable.
 */
public class TimedHoming {
  private final HardStopHoming homing;
  private final double timeoutSeconds;
  private double startSeconds = Double.NaN;

  public TimedHoming(HomingTarget target, HomingSettings settings, double timeoutSeconds) {
    homing = new HardStopHoming(target, settings);
    this.timeoutSeconds = timeoutSeconds;
  }

  public void start(double nowSeconds) {
    startSeconds = nowSeconds;
    homing.start();
  }

  /** Call once per loop after the mechanism's inputs are fresh. */
  public HomingProgress update(double nowSeconds) {
    if (homing.update()) {
      return HomingProgress.AT_STOP;
    }
    if (nowSeconds - startSeconds >= timeoutSeconds) {
      return HomingProgress.TIMED_OUT;
    }
    return HomingProgress.RUNNING;
  }

  /** Zeroes at the stop when it got there; otherwise just stops the mechanism. */
  public void finish() {
    homing.finish();
  }
}
