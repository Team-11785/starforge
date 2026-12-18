package org.team11785.starforge.feedback;

import org.team11785.starforge.diagnostics.MicrosecondClock;

/** A clock the test moves forward by hand. */
public class ManualClock implements MicrosecondClock {
  private static final long START_MICROSECONDS = 10_000_000;
  private static final double MICROSECONDS_PER_SECOND = 1_000_000.0;

  private long nowMicroseconds = START_MICROSECONDS;

  public void advanceSeconds(double seconds) {
    nowMicroseconds += Math.round(seconds * MICROSECONDS_PER_SECOND);
  }

  @Override
  public long nowMicroseconds() {
    return nowMicroseconds;
  }
}
