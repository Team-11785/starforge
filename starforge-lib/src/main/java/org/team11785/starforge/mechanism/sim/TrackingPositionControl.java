package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.model.PositionFeedforward;

/**
 * A position closed loop with a velocity feedforward, as a Talon FX runs PositionVoltage with its
 * Velocity field set: kP on position error, kD on velocity error and the feedforward at the target
 * velocity. No profile, so it is for small corrections around a moving target.
 */
public class TrackingPositionControl implements SimControl {
  private static final double NO_ACCELERATION = 0.0;

  private final LiveGains gains;
  private final PositionFeedforward feedforward;
  private double targetPosition = 0.0;
  private double targetVelocity = 0.0;

  public TrackingPositionControl(LiveGains gains, PositionFeedforward feedforward) {
    this.gains = gains;
    this.feedforward = feedforward;
  }

  public void setTarget(double position, double velocity) {
    targetPosition = position;
    targetVelocity = velocity;
  }

  @Override
  public void start(double position, double velocity) {}

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    MechanismGains current = gains.current();
    return current.kP() * (targetPosition - position)
        + current.kD() * (targetVelocity - velocity)
        + feedforward.output(position, targetVelocity, NO_ACCELERATION);
  }
}
