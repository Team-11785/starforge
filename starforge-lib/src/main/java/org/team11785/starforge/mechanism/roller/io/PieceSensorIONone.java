package org.team11785.starforge.mechanism.roller.io;

/** No piece sensor: never tripped. Pair the roller with a current detector instead. */
public class PieceSensorIONone implements PieceSensorIO {
  @Override
  public boolean tripped() {
    return false;
  }

  @Override
  public boolean connected() {
    return true;
  }
}
