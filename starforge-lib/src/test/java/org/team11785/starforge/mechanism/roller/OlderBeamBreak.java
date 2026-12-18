package org.team11785.starforge.mechanism.roller;

import org.team11785.starforge.mechanism.roller.io.PieceSensorIO;

/** A robot's piece sensor written against the old two-method form. */
class OlderBeamBreak implements PieceSensorIO {
  @Override
  @SuppressWarnings("deprecation")
  public boolean tripped() {
    return true;
  }

  @Override
  @SuppressWarnings("deprecation")
  public boolean connected() {
    return true;
  }
}
