package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.model.PositionFeedforward;

/**
 * Motion Magic as the Talon FX runs it: follow a profile toward the goal, with kP on position
 * error, kD on velocity error and the full feedforward on the profile's setpoint. The output is in
 * the gains' unit (volts, or amps for torque-current control).
 */
public class ProfiledPositionControl implements SimControl {
  private final SetpointProfile profile;
  private final LiveGains gains;
  private final PositionFeedforward feedforward;
  private double goalPosition = 0.0;

  public ProfiledPositionControl(
      SetpointProfile profile, LiveGains gains, PositionFeedforward feedforward) {
    this.profile = profile;
    this.gains = gains;
    this.feedforward = feedforward;
  }

  public void setGoal(double position) {
    goalPosition = position;
  }

  public double goal() {
    return goalPosition;
  }

  @Override
  public void start(double position, double velocity) {
    profile.reset(position, velocity);
  }

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    profile.advance(goalPosition, dtSeconds);
    MechanismGains current = gains.current();
    return current.kP() * (profile.position() - position)
        + current.kD() * (profile.velocity() - velocity)
        + feedforward.output(position, profile.velocity(), profile.acceleration());
  }
}
