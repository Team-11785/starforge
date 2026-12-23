package org.team11785.starforge.swerve.sim;

import org.team11785.starforge.motion.ExponentialMotion;
import org.team11785.starforge.motion.ProfileState;
import org.team11785.starforge.swerve.steer.SteerExpoLimits;
import org.wpilib.math.util.MathUtil;

/**
 * The moving setpoint of a Motion Magic Expo steer move, in radians. Every step profiles toward the
 * goal by the shortest way around the circle, like Phoenix's {@code ContinuousWrap}.
 */
public class WrappedExponentialSetpoint {
  private final ExponentialMotion motion;
  private final ProfileState setpoint = new ProfileState();
  private double accelerationRadPerSecSq = 0.0;

  public WrappedExponentialSetpoint(SteerExpoLimits limits, double maxVolts) {
    motion = new ExponentialMotion(maxVolts);
    motion.useModel(limits.kvVoltSecondsPerRadian(), limits.kaVoltSecondsSquaredPerRadian());
  }

  public void reset(double positionRadians, double velocityRadPerSec) {
    setpoint.set(positionRadians, velocityRadPerSec);
    accelerationRadPerSecSq = 0.0;
  }

  public void advance(double goalRadians, double dtSeconds) {
    double startVelocity = setpoint.velocity;
    motion.step(setpoint, shortestWayTo(goalRadians), dtSeconds);
    accelerationRadPerSecSq = (setpoint.velocity - startVelocity) / dtSeconds;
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
