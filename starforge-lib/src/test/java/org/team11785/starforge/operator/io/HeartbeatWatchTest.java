package org.team11785.starforge.operator.io;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HeartbeatWatchTest {
  private static final double TIMEOUT_SECONDS = 0.5;
  private static final long NO_BEAT = -1;

  private final HeartbeatWatch watch = new HeartbeatWatch(TIMEOUT_SECONDS);

  @Test
  void aliveWhileTheBeatKeepsChanging() {
    watch.isAlive(NO_BEAT, 0);

    assertTrue(watch.isAlive(1, 100_000));
    assertTrue(watch.isAlive(2, 400_000));
    assertTrue(watch.isAlive(3, 700_000));
  }

  @Test
  void deadOnceTheBeatStops() {
    watch.isAlive(NO_BEAT, 0);
    watch.isAlive(1, 100_000);

    assertTrue(watch.isAlive(1, 600_000));
    assertFalse(watch.isAlive(1, 600_001));
  }

  @Test
  void deadUntilTheFirstChange() {
    assertFalse(watch.isAlive(NO_BEAT, 0));
    assertFalse(watch.isAlive(NO_BEAT, 300_000));
  }

  @Test
  void aBeatLeftOnTheServerByAGoneAppIsNotAlive() {
    assertFalse(watch.isAlive(41, 0));
    assertFalse(watch.isAlive(41, 100_000));
  }
}
