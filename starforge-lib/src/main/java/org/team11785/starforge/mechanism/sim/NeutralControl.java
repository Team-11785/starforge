package org.team11785.starforge.mechanism.sim;

/** Motor output off. */
public class NeutralControl implements SimControl {
  @Override
  public void start(double position, double velocity) {}

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    return 0.0;
  }
}
