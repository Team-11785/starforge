package org.team11785.starforge.operator.io;

/**
 * Decides whether the app is alive from how recently its heartbeat counter changed. The first value
 * seen is only a baseline: a heartbeat left on the server by an app that has since gone does not
 * count. Plain logic, so the timeout is tested without NetworkTables.
 */
public class HeartbeatWatch {
  private static final long NEVER = Long.MIN_VALUE;

  private final long timeoutMicroseconds;
  private boolean hasBaseline = false;
  private long lastBeat = 0;
  private long lastChangeMicroseconds = NEVER;

  public HeartbeatWatch(double timeoutSeconds) {
    timeoutMicroseconds = Math.round(timeoutSeconds * 1_000_000.0);
  }

  /** Call once per loop with the heartbeat's latest value and the current time. */
  public boolean isAlive(long beat, long nowMicroseconds) {
    if (!hasBaseline) {
      hasBaseline = true;
      lastBeat = beat;
    } else if (beat != lastBeat) {
      lastBeat = beat;
      lastChangeMicroseconds = nowMicroseconds;
    }
    return lastChangeMicroseconds != NEVER
        && nowMicroseconds - lastChangeMicroseconds <= timeoutMicroseconds;
  }
}
