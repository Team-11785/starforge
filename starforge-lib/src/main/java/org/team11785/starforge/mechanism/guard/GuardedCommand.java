package org.team11785.starforge.mechanism.guard;

/** What a guarded mechanism was last told to do, and which way that drives it. */
public class GuardedCommand {
  private static final double NO_GOAL = Double.NaN;
  private static final double NO_VOLTS = 0.0;

  private double volts = NO_VOLTS;
  private double goal = NO_GOAL;

  public void voltage(double newVolts) {
    volts = newVolts;
    goal = NO_GOAL;
  }

  public void goal(double newGoal) {
    goal = newGoal;
    volts = NO_VOLTS;
  }

  public void stopped() {
    voltage(NO_VOLTS);
  }

  /** Positive toward the forward end, negative toward the reverse end, 0 when idle. */
  public double direction(double position) {
    return Double.isNaN(goal) ? Math.signum(volts) : Math.signum(goal - position);
  }
}
