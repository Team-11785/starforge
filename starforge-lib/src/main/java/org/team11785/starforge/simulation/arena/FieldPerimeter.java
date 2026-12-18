package org.team11785.starforge.simulation.arena;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * The walls of the day-1 sim field. Start from {@link #rectangle} (the field's outer walls) and add
 * a wall per straight edge the new game puts on the carpet once the field drawings are out.
 */
public record FieldPerimeter(List<WallSegment> walls) {
  private static final double ORIGIN = 0.0;

  public FieldPerimeter {
    walls = List.copyOf(walls);
  }

  /** The four outer walls of a field this long (x) and wide (y), blue alliance wall at x = 0. */
  public static FieldPerimeter rectangle(double lengthMeters, double widthMeters) {
    return new FieldPerimeter(
        List.of(
            new WallSegment(ORIGIN, ORIGIN, lengthMeters, ORIGIN),
            new WallSegment(lengthMeters, ORIGIN, lengthMeters, widthMeters),
            new WallSegment(lengthMeters, widthMeters, ORIGIN, widthMeters),
            new WallSegment(ORIGIN, widthMeters, ORIGIN, ORIGIN)));
  }

  /** The four outer walls of the field an AprilTag layout describes (its length and width). */
  public static FieldPerimeter outerWalls(AprilTagFieldLayout fieldLayout) {
    return rectangle(fieldLayout.getFieldLength(), fieldLayout.getFieldWidth());
  }

  public FieldPerimeter withWall(WallSegment wall) {
    return withWalls(List.of(wall));
  }

  public FieldPerimeter withWalls(List<WallSegment> added) {
    List<WallSegment> extended = new ArrayList<>(walls);
    extended.addAll(added);
    return new FieldPerimeter(extended);
  }
}
