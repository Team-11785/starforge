package org.team11785.starforge.simulation.gamepiece;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IntakeToHolderFeedTest {
  private static final double TRAVEL_METERS = 0.2;
  private static final double FEED_SPEED = 5.0;
  private static final double STOPPED = 0.0;
  private static final double LOOP_SECONDS = 0.02;
  private static final int LOOPS_TO_ARRIVE = 2;
  private static final int CAPACITY = 1;

  private final FakeIntakeZone zone = new FakeIntakeZone();
  private final PieceHolder holder = new PieceHolder(CAPACITY, 0);
  private final IntakeToHolderFeed feed =
      new IntakeToHolderFeed(zone, new PieceTravel(TRAVEL_METERS), holder);

  @Test
  void collectingFollowsTheRobot() {
    feed.update(true, STOPPED, LOOP_SECONDS);
    assertTrue(zone.collecting);

    feed.update(false, STOPPED, LOOP_SECONDS);
    assertFalse(zone.collecting);
  }

  @Test
  void pieceWaitsInTheZoneWhileTheFeedIsStopped() {
    zone.piecesInZone = 1;
    feed.update(true, STOPPED, LOOP_SECONDS);

    assertEquals(1, zone.piecesInZone);
    assertFalse(feed.isPieceTravelling());
  }

  @Test
  void pieceTravelsThenReachesTheHolder() {
    zone.piecesInZone = 1;
    feed.update(true, FEED_SPEED, LOOP_SECONDS);
    assertTrue(feed.isPieceTravelling());
    assertFalse(holder.isPieceHeld());

    runFeed(LOOPS_TO_ARRIVE);

    assertTrue(holder.isPieceHeld());
    assertFalse(feed.isPieceTravelling());
  }

  @Test
  void fullHolderLeavesThePieceInTheZone() {
    holder.add();
    zone.piecesInZone = 1;
    runFeed(LOOPS_TO_ARRIVE);

    assertEquals(1, zone.piecesInZone);
    assertEquals(CAPACITY, holder.count());
  }

  private void runFeed(int loops) {
    for (int loop = 0; loop < loops; loop++) {
      feed.update(true, FEED_SPEED, LOOP_SECONDS);
    }
  }
}
