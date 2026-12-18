package org.team11785.starforge.mechanism.roller.io;

/** A simulated piece sensor, set by the game-piece simulation (maple-sim or a test). */
public class PieceSensorIOSim implements PieceSensorIO {
  private boolean tripped = false;

  public void setTripped(boolean pieceSeen) {
    tripped = pieceSeen;
  }

  @Override
  public boolean tripped() {
    return tripped;
  }

  @Override
  public boolean connected() {
    return true;
  }
}
