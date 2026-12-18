package org.team11785.starforge.sensor.distance;

/**
 * How realistic a simulated distance sensor is. Deterministic for a given seed.
 *
 * @param noiseMeters standard deviation of the Gaussian noise
 * @param dropoutProbability chance per loop that a reading is invalid, from 0 to 1
 * @param range the distances it reads; outside them readings are invalid
 * @param seed the random seed
 */
public record SimDistanceSettings(
    double noiseMeters, double dropoutProbability, DistanceRange range, long seed) {
  private static final double NO_NOISE = 0.0;
  private static final double NEVER = 0.0;
  private static final long ANY_SEED = 0L;

  /** A perfect sensor over a range. */
  public static SimDistanceSettings ideal(DistanceRange range) {
    return new SimDistanceSettings(NO_NOISE, NEVER, range, ANY_SEED);
  }
}
