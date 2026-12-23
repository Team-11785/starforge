package org.team11785.starforge.mechanism.sim;

/** Something that takes current from the simulated battery. */
public interface ElectricalLoad {
  /** Negative while a braking motor gives current back. */
  double supplyAmps();
}
