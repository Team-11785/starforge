package org.team11785.starforge.diagnostics;

/**
 * A clock that moves one robot loop at a time, with a repeating jitter. Two built from the same
 * numbers stand for a log's timestamps on the robot and in replay; one built from other numbers
 * stands for the wall clock of a replay, which runs as fast as the computer can.
 */
public class SteppedClock implements MicrosecondClock {
  private static final int JITTER_CYCLE = 3;

  private final long startMicroseconds;
  private final long periodMicroseconds;
  private final long jitterMicroseconds;
  private long loop = 0;

  public SteppedClock(long startMicroseconds, long periodMicroseconds, long jitterMicroseconds) {
    this.startMicroseconds = startMicroseconds;
    this.periodMicroseconds = periodMicroseconds;
    this.jitterMicroseconds = jitterMicroseconds;
  }

  public void nextLoop() {
    loop++;
  }

  @Override
  public long nowMicroseconds() {
    return startMicroseconds
        + loop * periodMicroseconds
        + (loop % JITTER_CYCLE) * jitterMicroseconds;
  }
}
