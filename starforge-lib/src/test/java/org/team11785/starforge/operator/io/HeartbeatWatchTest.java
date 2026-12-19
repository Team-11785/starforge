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
    assertTrue(watch.isAlive(1, 0));
    assertTrue(watch.isAlive(2, 300_000));
    assertTrue(watch.isAlive(3, 600_000));
  }

  @Test
  void deadOnceTheBeatStops() {
    watch.isAlive(1, 0);

    assertTrue(watch.isAlive(1, 500_000));
    assertFalse(watch.isAlive(1, 500_001));
  }

  @Test
  void deadBeforeTheFirstChange() {
    HeartbeatWatch fresh = new HeartbeatWatch(TIMEOUT_SECONDS);

    assertTrue(fresh.isAlive(NO_BEAT, 0));
    assertFalse(fresh.isAlive(NO_BEAT, 600_000));
  }
}
