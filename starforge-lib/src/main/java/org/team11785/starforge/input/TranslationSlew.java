package org.team11785.starforge.input;

/**
 * Slew-limits a stick's two translation axes as one arrow. Limiting each axis alone bends a
 * diagonal: the shorter axis arrives first and the robot starts off in the wrong direction.
 */
public class TranslationSlew {
  private final double maxStepPerLoop;
  private double forward;
  private double left;

  public TranslationSlew(double ratePerSecond, double loopSeconds) {
    maxStepPerLoop = ratePerSecond * loopSeconds;
  }

  public void reset() {
    forward = 0.0;
    left = 0.0;
  }

  /** Moves one loop's step toward the wanted translation. */
  public void moveToward(double wantedForward, double wantedLeft) {
    double forwardGap = wantedForward - forward;
    double leftGap = wantedLeft - left;
    double gap = Math.hypot(forwardGap, leftGap);
    double share = gap <= maxStepPerLoop ? 1.0 : maxStepPerLoop / gap;
    forward += forwardGap * share;
    left += leftGap * share;
  }

  public double forward() {
    return forward;
  }

  public double left() {
    return left;
  }
}
