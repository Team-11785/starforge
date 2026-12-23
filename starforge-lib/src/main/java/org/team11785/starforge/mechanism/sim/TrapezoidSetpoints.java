package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.motion.ProfileState;
import org.team11785.starforge.motion.TrapezoidMotion;

/**
 * Motion Magic's trapezoid, regenerated from the last setpoint every step as the Talon does, toward
 * rest at the goal.
 */
public class TrapezoidSetpoints implements SetpointProfile {
  private static final double AT_REST = 0.0;

  private final TrapezoidMotion motion;
  private final ProfileState setpoint = new ProfileState();
  private double acceleration = 0.0;

  public TrapezoidSetpoints(MotionConstraints constraints) {
    motion = new TrapezoidMotion(constraints.cruiseVelocity(), constraints.acceleration());
  }

  @Override
  public void useConstraints(MotionConstraints constraints) {
    motion.useLimits(constraints.cruiseVelocity(), constraints.acceleration());
  }

  @Override
  public void reset(double newPosition, double newVelocity) {
    setpoint.set(newPosition, newVelocity);
    acceleration = 0.0;
  }

  @Override
  public void advance(double goalPosition, double dtSeconds) {
    double startVelocity = setpoint.velocity;
    motion.step(setpoint, goalPosition, AT_REST, dtSeconds);
    acceleration = (setpoint.velocity - startVelocity) / dtSeconds;
  }

  @Override
  public double position() {
    return setpoint.position;
  }

  @Override
  public double velocity() {
    return setpoint.velocity;
  }

  @Override
  public double acceleration() {
    return acceleration;
  }
}
