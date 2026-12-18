package org.team11785.starforge.mechanism.sim;

/** A fixed voltage, like a Talon FX VoltageOut request. */
public class VoltageControl implements SimControl {
  private double requestedVolts = 0.0;

  public void setVolts(double volts) {
    requestedVolts = volts;
  }

  @Override
  public void start(double position, double velocity) {}

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    return requestedVolts;
  }
}
