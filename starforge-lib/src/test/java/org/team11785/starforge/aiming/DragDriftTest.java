package org.team11785.starforge.aiming;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.aiming.ballistic.DragModel;

class DragDriftTest {
  private static final double FLIGHT_SECONDS = 1.0;
  private static final double EPSILON = 1e-6;

  @Test
  void dragShortensTheDrift() {
    double drift = new DragDrift(0.2).driftSeconds(FLIGHT_SECONDS);

    assertEquals((1.0 - Math.exp(-0.2)) / 0.2, drift, EPSILON);
    assertTrue(drift < FLIGHT_SECONDS);
  }

  @Test
  void almostNoDragDriftsForTheWholeFlight() {
    assertEquals(FLIGHT_SECONDS, new DragDrift(1e-9).driftSeconds(FLIGHT_SECONDS), EPSILON);
  }

  @Test
  void aVacuumNeedsTheUndampedDrift() {
    assertThrows(IllegalArgumentException.class, () -> DragDrift.from(DragModel.NONE, 7.0));
  }
}
