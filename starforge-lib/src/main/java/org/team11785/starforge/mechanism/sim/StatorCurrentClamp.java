package org.team11785.starforge.mechanism.sim;

/**
 * Keeps the simulated stator current within the motors' limit by bounding the voltage around the
 * plant's back-EMF, the way a motor controller's stator limit behaves.
 */
public class StatorCurrentClamp {
  private final SimPlant plant;
  private final double totalLimitAmps;

  public StatorCurrentClamp(SimPlant plant, double totalLimitAmps) {
    this.plant = plant;
    this.totalLimitAmps = totalLimitAmps;
  }

  public double clamp(double volts) {
    double lowest = plant.voltsForStatorCurrent(-totalLimitAmps);
    double highest = plant.voltsForStatorCurrent(totalLimitAmps);
    return Math.max(lowest, Math.min(highest, volts));
  }
}
