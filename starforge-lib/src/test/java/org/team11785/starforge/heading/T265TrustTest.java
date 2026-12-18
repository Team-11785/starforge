package org.team11785.starforge.heading;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class T265TrustTest {
  private static final double FRESH_SECONDS = 0.01;
  private static final double STALE_SECONDS = 0.5;
  private static final long HIGH_CONFIDENCE = 3;
  private static final long LOW_CONFIDENCE = 1;
  private static final long TRACKING_FAILED = 0;

  @Test
  void trustsAFreshTrackingReading() {
    assertTrue(T265Trust.isTrusted(FRESH_SECONDS, HIGH_CONFIDENCE));
  }

  @Test
  void trustsLowConfidence() {
    assertTrue(T265Trust.isTrusted(FRESH_SECONDS, LOW_CONFIDENCE));
  }

  @Test
  void rejectsFailedTracking() {
    assertFalse(T265Trust.isTrusted(FRESH_SECONDS, TRACKING_FAILED));
  }

  @Test
  void rejectsAStaleReading() {
    assertFalse(T265Trust.isTrusted(STALE_SECONDS, HIGH_CONFIDENCE));
  }

  @Test
  void acceptsTheExactAgeLimit() {
    assertTrue(T265Trust.isTrusted(T265Trust.MAX_AGE_SECONDS, HIGH_CONFIDENCE));
  }

  @Test
  void rejectsATimestampFromTheFuture() {
    assertFalse(T265Trust.isTrusted(-FRESH_SECONDS, HIGH_CONFIDENCE));
  }
}
