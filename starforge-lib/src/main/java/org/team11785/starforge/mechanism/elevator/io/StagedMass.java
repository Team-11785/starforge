package org.team11785.starforge.mechanism.elevator.io;

import org.team11785.starforge.mechanism.elevator.ElevatorStages;
import org.team11785.starforge.mechanism.sim.InertiaSource;
import org.team11785.starforge.mechanism.sim.PlantMismatch;

/** The simulated elevator's moving mass: the mass of the stage the carriage is in. */
public class StagedMass implements InertiaSource {
  private final ElevatorStages stages;
  private final PlantMismatch mismatch;

  public StagedMass(ElevatorStages stages, PlantMismatch mismatch) {
    this.stages = stages;
    this.mismatch = mismatch;
  }

  @Override
  public double inertiaAt(double heightMeters) {
    return mismatch.scaleInertia(stages.stage(stages.stageAt(heightMeters)).movingMassKg());
  }
}
