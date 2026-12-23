package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.motion.ExponentialMotion;
import org.team11785.starforge.motion.ProfileState;

/**
 * Motion Magic Expo: the fastest move the kV/kA model allows with the given voltage headroom. It
 * reads kV and kA from the live gains, so tuning them reshapes the profile. The cruise-velocity cap
 * is not modeled.
 */
public class ExponentialSetpoints implements SetpointProfile {
  private final LiveGains gains;
  private final ExponentialMotion motion;
  private final ProfileState setpoint = new ProfileState();
  private double acceleration = 0.0;

  public ExponentialSetpoints(LiveGains gains, double maxVolts) {
    this.gains = gains;
    motion = new ExponentialMotion(maxVolts);
  }

  @Override
  public void useConstraints(MotionConstraints constraints) {}

  @Override
  public void reset(double newPosition, double newVelocity) {
    setpoint.set(newPosition, newVelocity);
    acceleration = 0.0;
  }

  @Override
  public void advance(double goalPosition, double dtSeconds) {
    MechanismGains current = gains.current();
    motion.useModel(current.kV(), current.kA());
    double startVelocity = setpoint.velocity;
    motion.step(setpoint, goalPosition, dtSeconds);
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
