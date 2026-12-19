package org.team11785.starforge.aiming.sim;

/** Shots fired from one (distance, robot speed) cell of the hit-rate table. */
final class CellTally {
  private int hits;
  private int inRange;
  private int outOfRange;
  private double worstMissMeters;

  void addInRange(double missMeters, double targetRadiusMeters) {
    inRange++;
    hits += missMeters <= targetRadiusMeters ? 1 : 0;
    worstMissMeters = Math.max(worstMissMeters, missMeters);
  }

  void addOutOfRange() {
    outOfRange++;
  }

  double hitRate() {
    return inRange == 0 ? 1.0 : (double) hits / inRange;
  }

  int hits() {
    return hits;
  }

  int inRange() {
    return inRange;
  }

  int outOfRange() {
    return outOfRange;
  }

  double worstMissMeters() {
    return worstMissMeters;
  }

  String text() {
    return String.format("%2d/%-2d %4.2f m %2d out", hits, inRange, worstMissMeters, outOfRange);
  }
}
