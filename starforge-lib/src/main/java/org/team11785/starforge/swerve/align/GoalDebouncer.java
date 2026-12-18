package org.team11785.starforge.swerve.align;

/**
 * True once a condition has held for a set time. Counts the loop time it is given instead of
 * reading a clock, so tests and replay see the same answer.
 */
public class GoalDebouncer {
  /** Loop times summed in floating point land a hair short of round numbers like 0.1 s. */
  private static final double ROUNDING_SECONDS = 1e-9;

  private final double requiredSeconds;
  private double heldSeconds = 0.0;

  public GoalDebouncer(double requiredSeconds) {
    this.requiredSeconds = requiredSeconds;
  }

  public void reset() {
    heldSeconds = 0.0;
  }

  public boolean update(boolean condition, double dtSeconds) {
    heldSeconds = condition ? heldSeconds + dtSeconds : 0.0;
    return heldSeconds + ROUNDING_SECONDS >= requiredSeconds;
  }
}
