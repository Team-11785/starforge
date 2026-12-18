package org.team11785.starforge.mechanism.model;

import org.team11785.starforge.mechanism.config.MechanismGains;

/** kS + kG + kV + kA feedforward, computed the way a Talon FX computes it. */
public class MechanismFeedforward {
  private final MechanismGains gains;
  private final GravityLoad gravity;

  public MechanismFeedforward(MechanismGains gains, GravityLoad gravity) {
    this.gains = gains;
    this.gravity = gravity;
  }

  /**
   * @param measuredPosition where the mechanism is, which sets the gravity load
   * @param velocity the target velocity
   * @param acceleration the target acceleration
   */
  public double volts(double measuredPosition, double velocity, double acceleration) {
    return gains.kS() * Math.signum(velocity)
        + gains.kG() * gravity.kGScale(measuredPosition)
        + gains.kV() * velocity
        + gains.kA() * acceleration;
  }
}
