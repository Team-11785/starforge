package org.team11785.starforge.swerve.sim;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.trajectory.ExponentialProfile;
import edu.wpi.first.math.trajectory.ExponentialProfile.Constraints;
import edu.wpi.first.math.trajectory.ExponentialProfile.State;
import org.team11785.starforge.swerve.steer.SteerExpoLimits;

/**
 * The moving setpoint of a Motion Magic Expo steer move, in radians. Every step profiles toward the
 * goal by the shortest way around the circle, like Phoenix's {@code ContinuousWrap}.
 */
public class WrappedExponentialSetpoint {
  private static final double AT_REST = 0.0;

  private final ExponentialProfile profile;
  private State setpoint = new State();
  private double accelerationRadPerSecSq = 0.0;

  public WrappedExponentialSetpoint(SteerExpoLimits limits, double maxVolts) {
    profile =
        new ExponentialProfile(
            Constraints.fromCharacteristics(
                maxVolts, limits.kvVoltSecondsPerRadian(), limits.kaVoltSecondsSquaredPerRadian()));
  }

  public void reset(double positionRadians, double velocityRadPerSec) {
    setpoint = new State(positionRadians, velocityRadPerSec);
    accelerationRadPerSecSq = 0.0;
  }

  public void advance(double goalRadians, double dtSeconds) {
    State goal = new State(shortestWayTo(goalRadians), AT_REST);
    State next = profile.calculate(dtSeconds, setpoint, goal);
    accelerationRadPerSecSq = (next.velocity - setpoint.velocity) / dtSeconds;
    setpoint = next;
  }

  public double positionRadians() {
    return setpoint.position;
  }

  public double velocityRadPerSec() {
    return setpoint.velocity;
  }

  public double accelerationRadPerSecSq() {
    return accelerationRadPerSecSq;
  }

  private double shortestWayTo(double goalRadians) {
    return setpoint.position + MathUtil.angleModulus(goalRadians - setpoint.position);
  }
}
