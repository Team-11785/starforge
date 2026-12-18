package org.team11785.starforge.simulation.gamepiece;

/** An intake zone holding however many pieces the test puts in it. */
class FakeIntakeZone implements IntakeZone {
  int piecesInZone = 0;
  boolean collecting = false;

  @Override
  public void run(boolean collecting) {
    this.collecting = collecting;
  }

  @Override
  public boolean takePiece() {
    if (piecesInZone == 0) {
      return false;
    }
    piecesInZone--;
    return true;
  }
}
