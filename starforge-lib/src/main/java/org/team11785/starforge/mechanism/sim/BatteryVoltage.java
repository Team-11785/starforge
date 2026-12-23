package org.team11785.starforge.mechanism.sim;

/** Where the simulated motors get their supply voltage. */
public interface BatteryVoltage {
  double volts();

  /** Lets a motor pull this battery down; a battery that never sags has no use for it. */
  default void connect(ElectricalLoad load) {}
}
