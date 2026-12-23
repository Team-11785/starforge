package org.team11785.starforge.simulation.arena;

import java.util.ArrayList;
import java.util.List;
import org.wpilib.fields.Field;

/**
 * The walls of the day-1 sim field. Start from {@link #rectangle} (the field's outer walls) and add
 * a wall per straight edge the new game puts on the carpet once the field drawings are out.
 */
public record FieldPerimeter(List<WallSegment> walls) {
  private static final double HALF = 0.5;

  public FieldPerimeter {
    walls = List.copyOf(walls);
  }

  /** The four outer walls of a field this long (x) and wide (y), centered on the origin. */
  public static FieldPerimeter rectangle(double lengthMeters, double widthMeters) {
    double x = lengthMeters * HALF;
    double y = widthMeters * HALF;
    return new FieldPerimeter(
        List.of(
            new WallSegment(-x, -y, x, -y),
            new WallSegment(x, -y, x, y),
            new WallSegment(x, y, -x, y),
            new WallSegment(-x, y, -x, -y)));
  }

  /** The four outer walls of the field an FieldTag layout describes (its length and width). */
  public static FieldPerimeter outerWalls(Field fieldLayout) {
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
