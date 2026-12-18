package org.team11785.starforge.tuning;

import edu.wpi.first.math.geometry.Translation2d;

/** Remembers where a run started and answers how far the robot is from there. */
public class DistanceFromStart {
  private Translation2d start = Translation2d.kZero;

  public void start(Translation2d startPosition) {
    start = startPosition;
  }

  public double distanceMeters(Translation2d currentPosition) {
    return currentPosition.getDistance(start);
  }
}
