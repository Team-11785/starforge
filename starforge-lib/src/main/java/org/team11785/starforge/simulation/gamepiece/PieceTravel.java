package org.team11785.starforge.simulation.gamepiece;

/**
 * One piece being pushed a fixed distance, such as from the intake to the holder, by rollers whose
 * surface speed the caller gives each loop. Only forward motion counts.
 */
public class PieceTravel {
  private final double distanceMeters;
  private double travelledMeters = 0.0;
  private boolean moving = false;

  public PieceTravel(double distanceMeters) {
    this.distanceMeters = distanceMeters;
  }

  public void start() {
    travelledMeters = 0.0;
    moving = true;
  }

  public boolean isMoving() {
    return moving;
  }

  /**
   * Pushes the piece along; does nothing while no piece is moving.
   *
   * @return true on the call where the piece arrives, after which it is no longer moving
   */
  public boolean advance(double surfaceSpeedMetersPerSec, double durationSeconds) {
    if (!moving) {
      return false;
    }
    travelledMeters += Math.max(surfaceSpeedMetersPerSec, 0.0) * durationSeconds;
    if (travelledMeters < distanceMeters) {
      return false;
    }
    moving = false;
    return true;
  }

  public double travelledMeters() {
    return travelledMeters;
  }
}
