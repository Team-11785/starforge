package org.team11785.starforge.aiming.ballistic;

/** Strategy: the launch angle above the horizon to use at a distance. */
public interface HoodSchedule {
  double launchAngleRadians(double distanceMeters);
}
