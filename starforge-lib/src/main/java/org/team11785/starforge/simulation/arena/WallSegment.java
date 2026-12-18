package org.team11785.starforge.simulation.arena;

import edu.wpi.first.math.geometry.Translation2d;

/** One straight wall the simulated robot bounces off, in blue-origin field meters. */
public record WallSegment(Translation2d start, Translation2d end) {
  public WallSegment(double startX, double startY, double endX, double endY) {
    this(new Translation2d(startX, startY), new Translation2d(endX, endY));
  }
}
