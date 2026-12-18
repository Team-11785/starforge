package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.trajectory.TrapezoidProfile;
import edu.wpi.first.math.trajectory.TrapezoidProfile.Constraints;
import edu.wpi.first.math.trajectory.TrapezoidProfile.State;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/** Motion Magic's trapezoid, regenerated from the last setpoint every step as the Talon does. */
public class TrapezoidSetpoints implements SetpointProfile {
  private final TrapezoidProfile profile;
  private final State goal = new State();
  private State setpoint = new State();
  private double acceleration = 0.0;

  public TrapezoidSetpoints(MotionConstraints constraints) {
    profile =
        new TrapezoidProfile(
            new Constraints(constraints.cruiseVelocity(), constraints.acceleration()));
  }

  @Override
  public void reset(double position, double velocity) {
    setpoint = new State(position, velocity);
    acceleration = 0.0;
  }

  @Override
  public void advance(double goalPosition, double dtSeconds) {
    goal.position = goalPosition;
    State next = profile.calculate(dtSeconds, setpoint, goal);
    acceleration = (next.velocity - setpoint.velocity) / dtSeconds;
    setpoint = next;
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
