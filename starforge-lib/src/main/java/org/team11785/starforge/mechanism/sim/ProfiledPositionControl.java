package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;

/**
 * Motion Magic as the Talon FX runs it: follow a profile toward the goal, with kP on position
 * error, kD on velocity error and the full feedforward on the profile's setpoint.
 */
public class ProfiledPositionControl implements SimControl {
  private final SetpointProfile profile;
  private final MechanismGains gains;
  private final MechanismFeedforward feedforward;
  private double goalPosition = 0.0;

  public ProfiledPositionControl(
      SetpointProfile profile, MechanismGains gains, MechanismFeedforward feedforward) {
    this.profile = profile;
    this.gains = gains;
    this.feedforward = feedforward;
  }

  public void setGoal(double position) {
    goalPosition = position;
  }

  @Override
  public void start(double position, double velocity) {
    profile.reset(position, velocity);
  }

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    profile.advance(goalPosition, dtSeconds);
    return gains.kP() * (profile.position() - position)
        + gains.kD() * (profile.velocity() - velocity)
        + feedforward.volts(position, profile.velocity(), profile.acceleration());
  }
}
