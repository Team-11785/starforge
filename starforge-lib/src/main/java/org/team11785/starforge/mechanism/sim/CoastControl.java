package org.team11785.starforge.mechanism.sim;

/**
 * Motor output off in coast mode: the windings are open, so no current flows. Modelled as the
 * voltage that exactly matches the back-EMF.
 */
public class CoastControl implements SimControl {
  private static final double NO_CURRENT = 0.0;

  private final SimPlant plant;

  public CoastControl(SimPlant plant) {
    this.plant = plant;
  }

  @Override
  public void start(double position, double velocity) {}

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    return plant.voltsForStatorCurrent(NO_CURRENT);
  }
}
