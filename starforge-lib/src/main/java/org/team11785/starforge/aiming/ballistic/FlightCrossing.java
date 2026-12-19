package org.team11785.starforge.aiming.ballistic;

/**
 * Where a flight crossed a horizontal distance from the launcher: its height, time and vertical
 * speed there, or not reached when it hit the carpet first. Mutable and reused.
 */
public class FlightCrossing {
  private boolean reached;
  private double heightMeters;
  private double timeSeconds;
  private double verticalSpeedMetersPerSec;

  void reachedAt(double height, double time, double verticalSpeed) {
    reached = true;
    heightMeters = height;
    timeSeconds = time;
    verticalSpeedMetersPerSec = verticalSpeed;
  }

  void fellShort() {
    reached = false;
    heightMeters = Double.NEGATIVE_INFINITY;
  }

  public boolean reached() {
    return reached;
  }

  public double heightMeters() {
    return heightMeters;
  }

  public double timeSeconds() {
    return timeSeconds;
  }

  public double verticalSpeedMetersPerSec() {
    return verticalSpeedMetersPerSec;
  }
}
