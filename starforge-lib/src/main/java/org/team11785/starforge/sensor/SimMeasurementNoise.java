package org.team11785.starforge.sensor;

import java.util.Random;

/**
 * Seeded Gaussian noise and random dropouts for a simulated sensor: the same seed gives the same
 * readings every run.
 */
public class SimMeasurementNoise {
  private final Random random;
  private final double standardDeviation;
  private final double dropoutProbability;

  /**
   * @param standardDeviation of the added noise, in the sensor's units; 0 for none
   * @param dropoutProbability chance per loop that a reading is lost, from 0 to 1
   * @param seed the random seed
   */
  public SimMeasurementNoise(double standardDeviation, double dropoutProbability, long seed) {
    random = new Random(seed);
    this.standardDeviation = standardDeviation;
    this.dropoutProbability = dropoutProbability;
  }

  public double noisy(double value) {
    return value + random.nextGaussian() * standardDeviation;
  }

  public boolean droppedOut() {
    return random.nextDouble() < dropoutProbability;
  }
}
