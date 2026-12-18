package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.trajectory.TrapezoidProfile;

/**
 * A trapezoid profile on the distance left to the goal: it starts at the robot's distance and speed
 * toward the goal and ends at zero distance, zero speed. Velocities are rates of change of that
 * distance, so moving toward the goal is negative.
 */
public class DistanceProfile {
  private static final TrapezoidProfile.State AT_GOAL = new TrapezoidProfile.State(0.0, 0.0);

  private final TrapezoidProfile.State setpoint = new TrapezoidProfile.State();
  private AlignConstraints constraints;
  private TrapezoidProfile profile;

  /**
   * @param speedTowardGoalMetersPerSec how fast the robot already closes in; capped at the limit
   */
  public void reset(
      double distanceMeters, double speedTowardGoalMetersPerSec, AlignConstraints limits) {
    useConstraints(limits);
    setpoint.position = distanceMeters;
    setpoint.velocity = -clampSpeed(speedTowardGoalMetersPerSec);
  }

  /** Advances one loop and returns the new setpoint (the same object every call). */
  public TrapezoidProfile.State step(double dtSeconds, AlignConstraints limits) {
    useConstraints(limits);
    TrapezoidProfile.State next = profile.calculate(dtSeconds, setpoint, AT_GOAL);
    setpoint.position = next.position;
    setpoint.velocity = next.velocity;
    return setpoint;
  }

  public TrapezoidProfile.State setpoint() {
    return setpoint;
  }

  /** Builds a new profile only when the limits change, which is rare. */
  private void useConstraints(AlignConstraints limits) {
    if (!limits.equals(constraints)) {
      constraints = limits;
      profile = new TrapezoidProfile(limits.linear());
    }
  }

  private double clampSpeed(double speedMetersPerSec) {
    double max = constraints.maxLinearVelocityMetersPerSec();
    return Math.max(-max, Math.min(max, speedMetersPerSec));
  }
}
