package org.team11785.starforge.operator;

import org.team11785.starforge.diagnostics.MicrosecondClock;

/** A clock that moves forward by one 20 ms robot loop at a time. */
public final class SteppedTestClock implements MicrosecondClock {
  public static final long LOOP_MICROSECONDS = 20_000;

  private long nowMicroseconds = 0;

  public void step() {
    nowMicroseconds += LOOP_MICROSECONDS;
  }

  public void advance(long microseconds) {
    nowMicroseconds += microseconds;
  }

  @Override
  public long nowMicroseconds() {
    return nowMicroseconds;
  }
}
