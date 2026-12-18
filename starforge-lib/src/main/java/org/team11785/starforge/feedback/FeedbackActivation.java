package org.team11785.starforge.feedback;

import org.team11785.starforge.diagnostics.MicrosecondClock;

/** When one request became active and when it expires, read from a clock. */
public final class FeedbackActivation {
  private static final long NO_EXPIRY = Long.MAX_VALUE;
  private static final double MICROSECONDS_PER_SECOND = 1_000_000.0;

  private final MicrosecondClock clock;
  private boolean active;
  private long startMicroseconds;
  private long expiryMicroseconds = NO_EXPIRY;

  public FeedbackActivation(MicrosecondClock clock) {
    this.clock = clock;
  }

  public void setActive(boolean shouldBeActive) {
    if (!shouldBeActive) {
      clear();
      return;
    }
    long now = clock.nowMicroseconds();
    restartIfInactive(now);
    expiryMicroseconds = NO_EXPIRY;
  }

  public void activateFor(double seconds) {
    long now = clock.nowMicroseconds();
    restartIfInactive(now);
    expiryMicroseconds = now + secondsToMicroseconds(seconds);
  }

  public void clear() {
    active = false;
  }

  public boolean isActiveAt(long nowMicroseconds) {
    return active && nowMicroseconds < expiryMicroseconds;
  }

  public boolean isActive() {
    return isActiveAt(clock.nowMicroseconds());
  }

  public long startMicroseconds() {
    return startMicroseconds;
  }

  public double secondsSinceStart(long nowMicroseconds) {
    return (nowMicroseconds - startMicroseconds) / MICROSECONDS_PER_SECOND;
  }

  private void restartIfInactive(long now) {
    if (!isActiveAt(now)) {
      active = true;
      startMicroseconds = now;
    }
  }

  private static long secondsToMicroseconds(double seconds) {
    return Math.round(seconds * MICROSECONDS_PER_SECOND);
  }
}
