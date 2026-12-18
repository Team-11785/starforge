package org.team11785.starforge.sensor.distance;

/**
 * The distances a sensor reads reliably. Outside it a reading is reported but not valid.
 *
 * @param minimumMeters closer than this the sensor is blind (MaxBotix about 0.3 m)
 * @param maximumMeters farther than this it reads noise or nothing
 */
public record DistanceRange(double minimumMeters, double maximumMeters) {
  public boolean contains(double distanceMeters) {
    return distanceMeters >= minimumMeters && distanceMeters <= maximumMeters;
  }
}
