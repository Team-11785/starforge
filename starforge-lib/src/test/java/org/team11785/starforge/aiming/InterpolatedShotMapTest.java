package org.team11785.starforge.aiming;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class InterpolatedShotMapTest {
  private static final double EPSILON = 1e-9;

  private final InterpolatedShotMap map =
      new InterpolatedShotMap(
          List.of(
              new ShotSolution(2.0, 300.0, 1.2, 0.8),
              new ShotSolution(3.0, 340.0, 1.1, 0.9),
              new ShotSolution(5.0, 420.0, 0.9, 1.1)));

  @Test
  void interpolatesBetweenRows() {
    assertEquals(320.0, map.flywheelRadiansPerSecond(2.5), EPSILON);
    assertEquals(1.0, map.hoodRadians(4.0), EPSILON);
    assertEquals(1.0, map.timeOfFlightSeconds(4.0), EPSILON);
  }

  @Test
  void returnsARowExactlyAtItsDistance() {
    assertEquals(340.0, map.flywheelRadiansPerSecond(3.0), EPSILON);
  }

  @Test
  void holdsTheEndRowsOutsideTheTable() {
    assertEquals(300.0, map.flywheelRadiansPerSecond(0.5), EPSILON);
    assertEquals(420.0, map.flywheelRadiansPerSecond(9.0), EPSILON);
    assertEquals(2.0, map.minimumDistanceMeters(), EPSILON);
    assertEquals(5.0, map.maximumDistanceMeters(), EPSILON);
  }

  @Test
  void refusesRowsOutOfOrder() {
    List<ShotSolution> unsorted =
        List.of(new ShotSolution(3.0, 1.0, 1.0, 1.0), new ShotSolution(2.0, 1.0, 1.0, 1.0));

    assertThrows(IllegalArgumentException.class, new ShotMapBuilding(unsorted));
  }
}
