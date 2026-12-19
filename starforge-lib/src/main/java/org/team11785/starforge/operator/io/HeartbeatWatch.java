package org.team11785.starforge.operator.io;

/**
 * Decides whether the app is alive from how recently its heartbeat counter changed. Plain logic, so
 * the timeout is tested without NetworkTables.
 */
public class HeartbeatWatch {
  private final long timeoutMicroseconds;
  private long lastBeat = Long.MIN_VALUE;
  private long lastChangeMicroseconds = Long.MIN_VALUE;

  public HeartbeatWatch(double timeoutSeconds) {
    timeoutMicroseconds = Math.round(timeoutSeconds * 1_000_000.0);
  }

  /** Call once per loop with the heartbeat's latest value and the current time. */
  public boolean isAlive(long beat, long nowMicroseconds) {
    if (beat != lastBeat) {
      lastBeat = beat;
      lastChangeMicroseconds = nowMicroseconds;
    }
    return lastChangeMicroseconds != Long.MIN_VALUE
        && nowMicroseconds - lastChangeMicroseconds <= timeoutMicroseconds;
  }
}
