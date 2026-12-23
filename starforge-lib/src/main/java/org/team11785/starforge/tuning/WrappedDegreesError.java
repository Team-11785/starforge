package org.team11785.starforge.tuning;

import org.wpilib.math.util.MathUtil;

/** Error between two angles in degrees, taking the short way around. */
public class WrappedDegreesError implements StepErrorMeasure {
  private static final double HALF_TURN_DEGREES = 180.0;

  @Override
  public double error(double measured, double target) {
    return MathUtil.inputModulus(measured - target, -HALF_TURN_DEGREES, HALF_TURN_DEGREES);
  }
}
