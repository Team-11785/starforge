package org.team11785.starforge.mechanism.seed;

/** Counts how often the skip alarm was raised. */
class RecordingBeltSkipAlarm implements BeltSkipAlarm {
  int raiseCount = 0;
  double lastDisagreement = 0.0;

  @Override
  public void raise(double disagreement) {
    raiseCount++;
    lastDisagreement = disagreement;
  }
}
