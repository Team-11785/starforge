package org.team11785.starforge.sensor.distance;

/** A target at a distance a test or a sim command sets. */
public class FixedDistanceSource implements SimDistanceSource {
  private double distanceMeters;

  public FixedDistanceSource(double distanceMeters) {
    this.distanceMeters = distanceMeters;
  }

  public void setDistanceMeters(double newDistanceMeters) {
    distanceMeters = newDistanceMeters;
  }

  @Override
  public double trueDistanceMeters() {
    return distanceMeters;
  }
}
