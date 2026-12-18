package org.team11785.starforge.mechanism.seed;

/** Told once when the motor encoder and the external sensor split apart while moving. */
public interface BeltSkipAlarm {
  void raise(double disagreement);
}
