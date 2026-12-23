package org.team11785.starforge.swerve.align;

import org.team11785.starforge.motion.ProfileState;
import org.team11785.starforge.motion.TrapezoidMotion;

/**
 * A trapezoid profile on the distance left to the goal: it starts at the robot's distance and speed
 * toward the goal and ends at zero distance, zero speed. Velocities are rates of change of that
 * distance, so moving toward the goal is negative.
 */
public class DistanceProfile {
  private static final double AT_GOAL = 0.0;
  private static final double AT_REST = 0.0;

  private final ProfileState setpoint = new ProfileState();
  private AlignConstraints constraints;
  private TrapezoidMotion motion;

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
  public ProfileState step(double dtSeconds, AlignConstraints limits) {
    useConstraints(limits);
    motion.step(setpoint, AT_GOAL, AT_REST, dtSeconds);
    return setpoint;
  }

  public ProfileState setpoint() {
    return setpoint;
  }

  /** Builds a new profile only when the limits change, which is rare. */
  private void useConstraints(AlignConstraints limits) {
    if (!limits.equals(constraints)) {
      constraints = limits;
      motion = new TrapezoidMotion(limits.linear().maxVelocity, limits.linear().maxAcceleration);
    }
  }

  private double clampSpeed(double speedMetersPerSec) {
    double max = constraints.maxLinearVelocityMetersPerSec();
    return Math.max(-max, Math.min(max, speedMetersPerSec));
  }
}
