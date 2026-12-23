package org.team11785.starforge.aiming;

/** A piece that keeps all of the launcher's velocity: right for a dense piece or a short flight. */
public class UndampedDrift implements PieceDrift {
  @Override
  public double driftSeconds(double timeOfFlightSeconds) {
    return timeOfFlightSeconds;
  }
}
