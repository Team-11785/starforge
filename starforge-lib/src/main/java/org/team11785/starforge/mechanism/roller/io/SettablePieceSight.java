package org.team11785.starforge.mechanism.roller.io;

import org.team11785.starforge.simulation.gamepiece.HeldPieceSensor;

/** A simulated piece a test or a sim command puts in place by hand. */
public class SettablePieceSight implements HeldPieceSensor {
  private boolean pieceHeld = false;

  public void set(boolean held) {
    pieceHeld = held;
  }

  @Override
  public boolean isPieceHeld() {
    return pieceHeld;
  }
}
