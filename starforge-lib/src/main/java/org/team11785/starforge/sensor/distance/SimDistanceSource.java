package org.team11785.starforge.sensor.distance;

/** What a simulated distance sensor really sees, before noise and dropouts. */
public interface SimDistanceSource {
  double trueDistanceMeters();
}
