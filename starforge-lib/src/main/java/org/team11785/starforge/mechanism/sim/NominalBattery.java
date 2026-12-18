package org.team11785.starforge.mechanism.sim;

/** A battery that never sags. Used by tests and by sims that do not model the battery. */
public class NominalBattery implements BatteryVoltage {
  public static final double NOMINAL_VOLTS = 12.0;

  @Override
  public double volts() {
    return NOMINAL_VOLTS;
  }
}
