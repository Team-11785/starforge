package org.team11785.starforge.hardware.rev;

/** Remembers every request sent to the Spark. */
class RecordingSetpointSink implements SparkSetpointSink {
  int sendCount = 0;
  double lastSetpoint;
  SparkSetpointKind lastKind;
  int lastSlot;
  double lastArbitraryFeedforwardVolts;

  @Override
  public void send(
      double setpoint, SparkSetpointKind kind, int slot, double arbitraryFeedforwardVolts) {
    sendCount++;
    lastSetpoint = setpoint;
    lastKind = kind;
    lastSlot = slot;
    lastArbitraryFeedforwardVolts = arbitraryFeedforwardVolts;
  }
}
