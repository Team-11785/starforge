package org.team11785.starforge.tuning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.wpi.first.math.geometry.Translation2d;
import org.junit.jupiter.api.Test;

class DistanceFromStartTest {
  private static final double EPSILON = 1e-12;

  @Test
  void measuresStraightLineFromTheStart() {
    DistanceFromStart distance = new DistanceFromStart();
    distance.start(new Translation2d(1.0, 1.0));

    assertEquals(5.0, distance.distanceMeters(new Translation2d(4.0, 5.0)), EPSILON);
  }
}
