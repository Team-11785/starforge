package org.team11785.starforge.simulation.arena;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.wpilib.fields.Field;
import org.wpilib.fields.FieldImage;
import org.wpilib.fields.FieldTag;
import org.wpilib.math.geometry.Translation2d;

class FieldPerimeterTest {
  private static final double LENGTH_METERS = 16.541;
  private static final double WIDTH_METERS = 8.069;
  private static final int OUTER_WALLS = 4;

  @Test
  void rectangleHasFourWallsMeetingAtTheFieldCorners() {
    FieldPerimeter perimeter = FieldPerimeter.rectangle(LENGTH_METERS, WIDTH_METERS);

    assertEquals(OUTER_WALLS, perimeter.walls().size());
    assertEquals(
        new Translation2d(-LENGTH_METERS / 2.0, -WIDTH_METERS / 2.0),
        perimeter.walls().get(0).start());
    assertEquals(
        new Translation2d(LENGTH_METERS / 2.0, WIDTH_METERS / 2.0), perimeter.walls().get(1).end());
    for (int i = 0; i < OUTER_WALLS; i++) {
      WallSegment wall = perimeter.walls().get(i);
      WallSegment next = perimeter.walls().get((i + 1) % OUTER_WALLS);
      assertEquals(wall.end(), next.start());
    }
  }

  @Test
  void withWallKeepsTheOuterWallsAndAddsOne() {
    WallSegment hubFace = new WallSegment(4.0, 3.5, 4.0, 4.5);

    FieldPerimeter perimeter =
        FieldPerimeter.rectangle(LENGTH_METERS, WIDTH_METERS).withWall(hubFace);

    assertEquals(OUTER_WALLS + 1, perimeter.walls().size());
    assertEquals(hubFace, perimeter.walls().get(OUTER_WALLS));
  }

  @Test
  void outerWallsTakeTheFieldSizeFromTheAprilTagLayout() {
    Field layout =
        new Field(
            "Test",
            "2027",
            "Test",
            new FieldImage("", 0, 0, 0, 0),
            LENGTH_METERS,
            WIDTH_METERS,
            "frc",
            List.<FieldTag>of());

    FieldPerimeter perimeter = FieldPerimeter.outerWalls(layout);

    assertEquals(FieldPerimeter.rectangle(LENGTH_METERS, WIDTH_METERS), perimeter);
  }

  @Test
  void withWallLeavesTheOriginalPerimeterUnchanged() {
    FieldPerimeter outer = FieldPerimeter.rectangle(LENGTH_METERS, WIDTH_METERS);

    outer.withWall(new WallSegment(1.0, 1.0, 2.0, 1.0));

    assertEquals(OUTER_WALLS, outer.walls().size());
  }

  @Test
  void withWallsAddsTheGameWallsAfterTheOuterWallsInOrder() {
    WallSegment first = new WallSegment(4.0, 3.5, 4.0, 4.5);
    WallSegment second = new WallSegment(12.5, 3.5, 12.5, 4.5);

    FieldPerimeter perimeter =
        FieldPerimeter.rectangle(LENGTH_METERS, WIDTH_METERS).withWalls(List.of(first, second));

    assertEquals(OUTER_WALLS + 2, perimeter.walls().size());
    assertEquals(first, perimeter.walls().get(OUTER_WALLS));
    assertEquals(second, perimeter.walls().get(OUTER_WALLS + 1));
  }
}
