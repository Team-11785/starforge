package org.team11785.starforge.hardware.phoenix;

/** A Talon with no hardware limits configured: never asserted, no signals registered. */
public class NoHardLimitState implements HardLimitState {
  @Override
  public boolean forwardAsserted() {
    return false;
  }

  @Override
  public boolean reverseAsserted() {
    return false;
  }
}
