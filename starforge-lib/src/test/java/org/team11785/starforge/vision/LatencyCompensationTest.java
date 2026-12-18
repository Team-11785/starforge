package org.team11785.starforge.vision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class LatencyCompensationTest {
  private static final double NOW_SECONDS = 20.0;
  private static final double EXTRA_LATENCY_SECONDS = 0.04;
  private static final double EPSILON = 1e-12;

  private final FakeVisionClock clock = new FakeVisionClock(NOW_SECONDS);

  @Test
  void subtractsTheExtraLatency() {
    LatencyCompensation latency = new LatencyCompensation(EXTRA_LATENCY_SECONDS, clock);

    assertEquals(19.9 - EXTRA_LATENCY_SECONDS, latency.captureTimestampSeconds(19.9), EPSILON);
  }

  @Test
  void neverReturnsATimeInTheFuture() {
    LatencyCompensation latency = new LatencyCompensation(0.0, clock);

    assertEquals(NOW_SECONDS, latency.captureTimestampSeconds(NOW_SECONDS + 1.0), EPSILON);
  }

  @Test
  void keepsTheSameObservationWhenNothingChanges() {
    LatencyCompensation latency = new LatencyCompensation(0.0, clock);
    PoseObservation observation = TestObservations.at(19.0);

    assertSame(observation, latency.compensate(observation));
  }

  @Test
  void rewritesTheTimestampWhenLatencyIsSet() {
    LatencyCompensation latency = new LatencyCompensation(EXTRA_LATENCY_SECONDS, clock);

    PoseObservation compensated = latency.compensate(TestObservations.at(19.0));

    assertEquals(19.0 - EXTRA_LATENCY_SECONDS, compensated.timestampSeconds(), EPSILON);
  }
}
