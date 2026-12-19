package org.team11785.starforge.aiming;

/**
 * Strategy: what to set for a shot at a distance. Lookups take and return primitives so they
 * allocate nothing in the loop. {@link InterpolatedShotMap} is a measured or generated table.
 */
public interface ShotMap {
  double flywheelRadiansPerSecond(double distanceMeters);

  double hoodRadians(double distanceMeters);

  double timeOfFlightSeconds(double distanceMeters);

  double minimumDistanceMeters();

  double maximumDistanceMeters();
}
