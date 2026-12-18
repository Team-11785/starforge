package org.team11785.starforge.simulation.gamepiece;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PieceTravelTest {
  private static final double EPSILON = 1e-9;
  private static final double DISTANCE_METERS = 0.3;
  private static final double LOOP_SECONDS = 0.02;
  private static final double SPEED_METERS_PER_SEC = 5.0;

  private final PieceTravel travel = new PieceTravel(DISTANCE_METERS);

  @Test
  void nothingMovesBeforeStart() {
    assertFalse(travel.advance(SPEED_METERS_PER_SEC, LOOP_SECONDS));
    assertFalse(travel.isMoving());
  }

  @Test
  void arrivesOnceTheDistanceIsCovered() {
    travel.start();
    for (int loop = 0; loop < 2; loop++) {
      assertFalse(travel.advance(SPEED_METERS_PER_SEC, LOOP_SECONDS));
    }

    assertTrue(travel.advance(SPEED_METERS_PER_SEC, LOOP_SECONDS));
    assertFalse(travel.isMoving());
  }

  @Test
  void reverseFeedDoesNotPullThePieceBack() {
    travel.start();
    travel.advance(SPEED_METERS_PER_SEC, LOOP_SECONDS);
    travel.advance(-SPEED_METERS_PER_SEC, LOOP_SECONDS);

    assertEquals(SPEED_METERS_PER_SEC * LOOP_SECONDS, travel.travelledMeters(), EPSILON);
  }
}
