package org.team11785.starforge.tuning;

import edu.wpi.first.math.MathUtil;

/**
 * Watches one module's steer angle after a step and measures reach time, settle time and overshoot.
 * Feed it every angle sample in time order.
 */
public class StepResponseTracker {
  private static final double HALF_TURN_DEGREES = 180.0;

  private final double targetDegrees;
  private final double stepDirection;
  private final double toleranceDegrees;
  private double reachSeconds = Double.NaN;
  private double settleSeconds = Double.NaN;
  private double overshootDegrees = 0.0;

  public StepResponseTracker(double startDegrees, double targetDegrees, double toleranceDegrees) {
    this.targetDegrees = targetDegrees;
    this.stepDirection = Math.signum(wrapDegrees(targetDegrees - startDegrees));
    this.toleranceDegrees = toleranceDegrees;
  }

  /** Adds one angle sample, taken the given time after the step was commanded. */
  public void addSample(double secondsSinceStep, double angleDegrees) {
    double errorDegrees = wrapDegrees(angleDegrees - targetDegrees);
    overshootDegrees = Math.max(overshootDegrees, errorDegrees * stepDirection);
    updateTimes(secondsSinceStep, Math.abs(errorDegrees) <= toleranceDegrees);
  }

  public SteerStepResult result() {
    return new SteerStepResult(reachSeconds, settleSeconds, overshootDegrees);
  }

  private void updateTimes(double secondsSinceStep, boolean withinTolerance) {
    if (!withinTolerance) {
      settleSeconds = Double.NaN;
      return;
    }
    if (Double.isNaN(reachSeconds)) {
      reachSeconds = secondsSinceStep;
    }
    if (Double.isNaN(settleSeconds)) {
      settleSeconds = secondsSinceStep;
    }
  }

  private static double wrapDegrees(double degrees) {
    return MathUtil.inputModulus(degrees, -HALF_TURN_DEGREES, HALF_TURN_DEGREES);
  }
}
