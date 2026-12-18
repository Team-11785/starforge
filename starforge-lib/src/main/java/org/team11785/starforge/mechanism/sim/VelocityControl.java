package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.MechanismGains;

/** Velocity closed loop like a Talon FX VelocityVoltage request: kP on error plus kS and kV. */
public class VelocityControl implements SimControl {
  private final MechanismGains gains;
  private double targetVelocity = 0.0;

  public VelocityControl(MechanismGains gains) {
    this.gains = gains;
  }

  public void setTargetVelocity(double velocity) {
    targetVelocity = velocity;
  }

  @Override
  public void start(double position, double velocity) {}

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    return gains.kP() * (targetVelocity - velocity)
        + gains.kS() * Math.signum(targetVelocity)
        + gains.kV() * targetVelocity;
  }
}
