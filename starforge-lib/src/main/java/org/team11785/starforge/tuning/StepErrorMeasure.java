package org.team11785.starforge.tuning;

/** How far a sample is from the target, signed. */
public interface StepErrorMeasure {
  double error(double measured, double target);
}
