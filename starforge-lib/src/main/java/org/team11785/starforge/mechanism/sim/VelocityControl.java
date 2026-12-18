package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;

/**
 * Velocity closed loop like a Talon FX VelocityVoltage request: kP on error plus kS and kV. The
 * output is in the gains' unit (volts, or amps for VelocityTorqueCurrentFOC).
 */
public class VelocityControl implements SimControl {
  private final LiveGains gains;
  private double targetVelocity = 0.0;

  public VelocityControl(LiveGains gains) {
    this.gains = gains;
  }

  public void setTargetVelocity(double velocity) {
    targetVelocity = velocity;
  }

  @Override
  public void start(double position, double velocity) {}

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    MechanismGains current = gains.current();
    return current.kP() * (targetVelocity - velocity)
        + current.kS() * Math.signum(targetVelocity)
        + current.kV() * targetVelocity;
  }
}
