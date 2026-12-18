package org.team11785.starforge.tuning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StepResponseTrackerTest {
  private static final double START_DEGREES = 0.0;
  private static final double TARGET_DEGREES = 90.0;
  private static final double TOLERANCE_DEGREES = 2.0;
  private static final double MAX_SETTLE_SECONDS = 0.120;
  private static final double MAX_OVERSHOOT_DEGREES = 2.0;
  private static final double EPSILON = 1e-9;

  private final StepResponseTracker tracker =
      new StepResponseTracker(START_DEGREES, TARGET_DEGREES, TOLERANCE_DEGREES);

  @Test
  void cleanStepPasses() {
    tracker.addSample(0.04, 45.0);
    tracker.addSample(0.08, 89.0);
    tracker.addSample(0.12, 90.0);

    StepResponse result = tracker.response();
    assertEquals(0.08, result.reachSeconds(), EPSILON);
    assertEquals(0.08, result.settleSeconds(), EPSILON);
    assertEquals(0.0, result.overshoot(), EPSILON);
    assertTrue(result.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT_DEGREES));
  }

  @Test
  void overshootIsMeasuredPastTheTarget() {
    tracker.addSample(0.04, 91.5);
    tracker.addSample(0.08, 95.0);
    tracker.addSample(0.12, 90.0);

    StepResponse result = tracker.response();
    assertEquals(5.0, result.overshoot(), EPSILON);
    assertFalse(result.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT_DEGREES));
  }

  @Test
  void leavingToleranceRestartsSettleButNotReach() {
    tracker.addSample(0.04, 89.0);
    tracker.addSample(0.08, 93.0);
    tracker.addSample(0.16, 90.5);

    StepResponse result = tracker.response();
    assertEquals(0.04, result.reachSeconds(), EPSILON);
    assertEquals(0.16, result.settleSeconds(), EPSILON);
    assertFalse(result.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT_DEGREES));
  }

  @Test
  void neverSettlingFails() {
    tracker.addSample(0.04, 30.0);

    StepResponse result = tracker.response();
    assertTrue(Double.isNaN(result.settleSeconds()));
    assertFalse(result.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT_DEGREES));
  }

  @Test
  void negativeStepCountsOvershootTheOtherWay() {
    StepResponseTracker downward = new StepResponseTracker(90.0, 0.0, TOLERANCE_DEGREES);
    downward.addSample(0.04, -3.0);
    downward.addSample(0.08, 0.0);

    assertEquals(3.0, downward.response().overshoot(), EPSILON);
  }

  @Test
  void angleWrapAroundIsHandled() {
    StepResponseTracker acrossWrap = new StepResponseTracker(90.0, 180.0, TOLERANCE_DEGREES);
    acrossWrap.addSample(0.04, -179.0);

    assertEquals(0.04, acrossWrap.response().reachSeconds(), EPSILON);
    assertEquals(1.0, acrossWrap.response().overshoot(), EPSILON);
  }

  @SuppressWarnings("deprecation")
  @Test
  void steerResultAdapterReadsTheOneResponse() {
    tracker.addSample(0.04, 93.0);
    tracker.addSample(0.08, 90.0);

    SteerStepResult adapter = tracker.result();
    StepResponse response = tracker.response();
    assertEquals(response.overshoot(), adapter.overshootDegrees(), EPSILON);
    assertEquals(response.settleSeconds(), adapter.settleSeconds(), EPSILON);
    assertEquals(response.reachSeconds(), adapter.reachSeconds(), EPSILON);
    assertFalse(adapter.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT_DEGREES));
  }
}
