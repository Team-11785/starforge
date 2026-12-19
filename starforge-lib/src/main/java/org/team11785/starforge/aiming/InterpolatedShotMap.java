package org.team11785.starforge.aiming;

import java.util.List;

/**
 * A shot table interpolated linearly between rows and held at the end rows outside them. Kept in
 * plain arrays, so a lookup allocates nothing (WPILib's {@code InterpolatingDoubleTreeMap} boxes
 * every key).
 */
public class InterpolatedShotMap implements ShotMap {
  private static final int FIRST = 0;
  private static final int MINIMUM_ROWS = 1;

  private final double[] distances;
  private final double[] flywheelSpeeds;
  private final double[] hoodAngles;
  private final double[] flightTimes;

  /**
   * @param rows sorted by strictly increasing distance
   */
  public InterpolatedShotMap(List<ShotSolution> rows) {
    requireSorted(rows);
    int count = rows.size();
    distances = new double[count];
    flywheelSpeeds = new double[count];
    hoodAngles = new double[count];
    flightTimes = new double[count];
    for (int i = 0; i < count; i++) {
      copyRow(i, rows.get(i));
    }
  }

  @Override
  public double flywheelRadiansPerSecond(double distanceMeters) {
    return interpolate(flywheelSpeeds, distanceMeters);
  }

  @Override
  public double hoodRadians(double distanceMeters) {
    return interpolate(hoodAngles, distanceMeters);
  }

  @Override
  public double timeOfFlightSeconds(double distanceMeters) {
    return interpolate(flightTimes, distanceMeters);
  }

  @Override
  public double minimumDistanceMeters() {
    return distances[FIRST];
  }

  @Override
  public double maximumDistanceMeters() {
    return distances[distances.length - 1];
  }

  public int rowCount() {
    return distances.length;
  }

  private void copyRow(int index, ShotSolution row) {
    distances[index] = row.distanceMeters();
    flywheelSpeeds[index] = row.flywheelRadiansPerSecond();
    hoodAngles[index] = row.hoodRadians();
    flightTimes[index] = row.timeOfFlightSeconds();
  }

  private double interpolate(double[] values, double distanceMeters) {
    if (distanceMeters <= minimumDistanceMeters()) {
      return values[FIRST];
    }
    if (distanceMeters >= maximumDistanceMeters()) {
      return values[values.length - 1];
    }
    int upper = firstRowBeyond(distanceMeters);
    int lower = upper - 1;
    double fraction = (distanceMeters - distances[lower]) / (distances[upper] - distances[lower]);
    return values[lower] + fraction * (values[upper] - values[lower]);
  }

  private int firstRowBeyond(double distanceMeters) {
    int low = FIRST;
    int high = distances.length - 1;
    while (low < high) {
      int middle = (low + high) >>> 1;
      if (distances[middle] > distanceMeters) {
        high = middle;
      } else {
        low = middle + 1;
      }
    }
    return low;
  }

  private static void requireSorted(List<ShotSolution> rows) {
    if (rows.size() < MINIMUM_ROWS) {
      throw new IllegalArgumentException("a shot map needs at least one row");
    }
    for (int i = 1; i < rows.size(); i++) {
      if (rows.get(i).distanceMeters() <= rows.get(i - 1).distanceMeters()) {
        throw new IllegalArgumentException("shot map rows must have increasing distances");
      }
    }
  }
}
