package org.team11785.starforge.tuning;

/** Plain difference, for heights, arm angles in radians and velocities. */
public class LinearError implements StepErrorMeasure {
  @Override
  public double error(double measured, double target) {
    return measured - target;
  }
}
