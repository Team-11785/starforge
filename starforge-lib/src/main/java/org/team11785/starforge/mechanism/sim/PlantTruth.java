package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.sensor.MechanismTruth;

/** Where a simulated plant really is, for sim sensors that do not share the motor's encoder. */
public class PlantTruth implements MechanismTruth {
  private final SimPlant plant;

  public PlantTruth(SimPlant plant) {
    this.plant = plant;
  }

  @Override
  public double position() {
    return plant.position();
  }

  @Override
  public double velocity() {
    return plant.velocity();
  }
}
