package org.team11785.starforge.tuning;

/**
 * Watches a value after a step and measures reach time, settle time and overshoot. Feed it every
 * sample in time order. The original form tracks a steer angle in degrees.
 */
public class StepResponseTracker {
  private final double targetValue;
  private final double stepDirection;
  private final double tolerance;
  private final StepErrorMeasure errorMeasure;
  private double reachSeconds = Double.NaN;
  private double settleSeconds = Double.NaN;
  private double overshoot = 0.0;

  /** Tracks a steer angle in degrees, wrapping across ±180°. */
  public StepResponseTracker(double startDegrees, double targetDegrees, double toleranceDegrees) {
    this(startDegrees, targetDegrees, toleranceDegrees, new WrappedDegreesError());
  }

  public StepResponseTracker(
      double startValue, double targetValue, double tolerance, StepErrorMeasure errorMeasure) {
    this.targetValue = targetValue;
    this.stepDirection = Math.signum(errorMeasure.error(targetValue, startValue));
    this.tolerance = tolerance;
    this.errorMeasure = errorMeasure;
  }

  /** Adds one sample, taken the given time after the step was commanded. */
  public void addSample(double secondsSinceStep, double measuredValue) {
    double error = errorMeasure.error(measuredValue, targetValue);
    overshoot = Math.max(overshoot, error * stepDirection);
    updateTimes(secondsSinceStep, Math.abs(error) <= tolerance);
  }

  /**
   * @deprecated use {@link #response()}, the one result record.
   */
  @Deprecated
  public SteerStepResult result() {
    return new SteerStepResult(response());
  }

  public StepResponse response() {
    return new StepResponse(reachSeconds, settleSeconds, overshoot);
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
}
