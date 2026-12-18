package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.trajectory.ExponentialProfile;
import edu.wpi.first.math.trajectory.ExponentialProfile.Constraints;
import edu.wpi.first.math.trajectory.ExponentialProfile.State;
import org.team11785.starforge.mechanism.config.MechanismGains;

/**
 * Motion Magic Expo: the fastest move the kV/kA model allows with the given voltage headroom. The
 * cruise-velocity cap is not modeled.
 */
public class ExponentialSetpoints implements SetpointProfile {
  private final ExponentialProfile profile;
  private final State goal = new State();
  private State setpoint = new State();
  private double acceleration = 0.0;

  public ExponentialSetpoints(MechanismGains gains, double maxVolts) {
    profile =
        new ExponentialProfile(Constraints.fromCharacteristics(maxVolts, gains.kV(), gains.kA()));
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
