package org.team11785.starforge.simulation.gamepiece;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PieceHolderTest {
  private static final int CAPACITY = 2;

  @Test
  void preloadIsHeldAndSensed() {
    PieceHolder holder = new PieceHolder(CAPACITY, 1);

    assertEquals(1, holder.count());
    assertTrue(holder.isPieceHeld());
  }

  @Test
  void preloadIsCappedAtCapacity() {
    assertEquals(CAPACITY, new PieceHolder(CAPACITY, 5).count());
  }

  @Test
  void addingStopsAtCapacity() {
    PieceHolder holder = new PieceHolder(CAPACITY, 0);

    assertTrue(holder.add());
    assertTrue(holder.add());
    assertFalse(holder.add());
    assertFalse(holder.hasRoom());
  }

  @Test
  void removingAnEmptyHolderFailsAndSensorReadsEmpty() {
    PieceHolder holder = new PieceHolder(CAPACITY, 0);

    assertFalse(holder.remove());
    assertFalse(holder.isPieceHeld());
  }
}
