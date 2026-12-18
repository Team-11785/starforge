package org.team11785.starforge.mechanism.roller.io;

/** No piece sensor: never tripped. Pair the roller with a current detector instead. */
public class PieceSensorIONone implements PieceSensorIO {
  @Override
  public void updateInputs(PieceSensorIOInputs inputs) {
    inputs.tripped = false;
    inputs.connected = true;
  }
}
