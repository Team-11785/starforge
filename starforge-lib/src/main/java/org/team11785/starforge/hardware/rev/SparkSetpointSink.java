package org.team11785.starforge.hardware.rev;

/** Where a closed-loop request goes: the leader Spark, or a recorder in tests. */
public interface SparkSetpointSink {
  /**
   * @param setpoint in mechanism units (m, rad, m/s, rad/s) or volts for {@link
   *     SparkSetpointKind#VOLTAGE}
   * @param slot the closed-loop slot, 0 to 3
   * @param arbitraryFeedforwardVolts added by the Spark after its PID, before current limits
   */
  void send(double setpoint, SparkSetpointKind kind, int slot, double arbitraryFeedforwardVolts);
}
