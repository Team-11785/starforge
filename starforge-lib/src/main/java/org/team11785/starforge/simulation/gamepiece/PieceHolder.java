package org.team11785.starforge.simulation.gamepiece;

/** Where pieces wait inside the robot after the intake, counted, up to a capacity. */
public class PieceHolder implements HeldPieceSensor {
  private final int capacity;
  private int count;

  /**
   * @param preloadedCount pieces already held at startup, e.g. a match preload
   */
  public PieceHolder(int capacity, int preloadedCount) {
    this.capacity = capacity;
    count = Math.min(preloadedCount, capacity);
  }

  public int count() {
    return count;
  }

  public boolean hasRoom() {
    return count < capacity;
  }

  /**
   * @return false when the holder was already full
   */
  public boolean add() {
    if (!hasRoom()) {
      return false;
    }
    count++;
    return true;
  }

  /**
   * @return false when there was nothing to remove
   */
  public boolean remove() {
    if (count == 0) {
      return false;
    }
    count--;
    return true;
  }

  @Override
  public boolean isPieceHeld() {
    return count > 0;
  }
}
