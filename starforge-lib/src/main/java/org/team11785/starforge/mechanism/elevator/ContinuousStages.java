package org.team11785.starforge.mechanism.elevator;

import java.util.Arrays;

/**
 * Continuous rigging: the carriage climbs first and picks up each stage in turn. The first pickup
 * is driven by the carriage, every later one by the stage before it.
 */
public class ContinuousStages implements StageKinematics {
  private final StagePickup[] pickups;

  public ContinuousStages(StagePickup... pickups) {
    this.pickups = Arrays.copyOf(pickups, pickups.length);
  }

  @Override
  public int stageCount() {
    return pickups.length;
  }

  @Override
  public void fillStageTravels(double carriageTravelMeters, double[] stageTravelsMeters) {
    double drivingTravel = carriageTravelMeters;
    for (int stage = 0; stage < pickups.length; stage++) {
      drivingTravel = pickups[stage].stageTravel(drivingTravel);
      stageTravelsMeters[stage] = drivingTravel;
    }
  }
}
