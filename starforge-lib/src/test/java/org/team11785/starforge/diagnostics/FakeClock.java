package org.team11785.starforge.diagnostics;

/** A clock the test moves forward by hand. */
class FakeClock implements MicrosecondClock {
  private static final long START_MICROSECONDS = 5_000_000;

  private long nowMicroseconds = START_MICROSECONDS;

  void advance(long microseconds) {
    nowMicroseconds += microseconds;
  }

  @Override
  public long nowMicroseconds() {
    return nowMicroseconds;
  }
}
