package org.team11785.starforge.mechanism.sim;

/** Flywheels and rollers: nothing pushes on the output. */
public class NoLoad implements PlantLoad {
  @Override
  public double opposingEffort(double position) {
    return 0.0;
  }
}
