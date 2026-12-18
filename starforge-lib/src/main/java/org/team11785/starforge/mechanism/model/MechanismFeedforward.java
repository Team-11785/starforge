package org.team11785.starforge.mechanism.model;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;

/** kS + kG + kV + kA feedforward, computed the way a Talon FX computes it. */
public class MechanismFeedforward implements PositionFeedforward {
  private final LiveGains gains;
  private final GravityLoad gravity;

  public MechanismFeedforward(LiveGains gains, GravityLoad gravity) {
    this.gains = gains;
    this.gravity = gravity;
  }

  public MechanismFeedforward(MechanismGains gains, GravityLoad gravity) {
    this(new LiveGains(gains), gravity);
  }

  @Override
  public double output(double measuredPosition, double velocity, double acceleration) {
    MechanismGains current = gains.current();
    return current.kS() * Math.signum(velocity)
        + current.kG() * gravity.kGScale(measuredPosition)
        + current.kV() * velocity
        + current.kA() * acceleration;
  }
}
