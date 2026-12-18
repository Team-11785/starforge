package org.team11785.starforge.mechanism.elevator;

/**
 * When a continuous-rigged stage starts moving: it rides at the driving part's travel plus the
 * offset, but never below its resting travel.
 *
 * @param offsetMeters stage travel minus driving-part travel once it is being pushed
 * @param restingTravelMeters the stage's travel while it sits still
 */
public record StagePickup(double offsetMeters, double restingTravelMeters) {

  public double stageTravel(double drivingTravelMeters) {
    return Math.max(drivingTravelMeters + offsetMeters, restingTravelMeters);
  }
}
