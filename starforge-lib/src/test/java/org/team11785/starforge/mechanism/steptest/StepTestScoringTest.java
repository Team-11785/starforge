package org.team11785.starforge.mechanism.steptest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.tuning.LinearError;
import org.team11785.starforge.tuning.StepResponse;
import org.team11785.starforge.tuning.StepResponseTracker;

class StepTestScoringTest {
  private static final double START_RADIANS_PER_SECOND = 0.0;
  private static final double STEP_RADIANS_PER_SECOND = 400.0;
  private static final double TOLERANCE = 5.0;
  private static final double MAX_SETTLE_SECONDS = 0.5;
  private static final double MAX_OVERSHOOT = 10.0;
  private static final double EPSILON = 1e-9;
  private static final double RAW_REACH_SECONDS = 1.1399950000000003;
  private static final double SETTLE_SECONDS = 0.25;
  private static final double RAW_OVERSHOOT = 0.0123456;
  private static final String FORMATTED_REPORT =
      "Elevator step test: reach 1.140 s, settle 0.250 s, overshoot 0.012 -> PASS";

  private final StepResponseTracker tracker =
      new StepResponseTracker(
          START_RADIANS_PER_SECOND, STEP_RADIANS_PER_SECOND, TOLERANCE, new LinearError());

  @Test
  void largeValuesAreNotWrappedLikeAngles() {
    tracker.addSample(0.1, 200.0);
    tracker.addSample(0.2, 398.0);
    tracker.addSample(0.3, 412.0);
    tracker.addSample(0.4, 401.0);

    StepResponse response = tracker.response();
    assertEquals(0.2, response.reachSeconds(), EPSILON);
    assertEquals(0.4, response.settleSeconds(), EPSILON);
    assertEquals(12.0, response.overshoot(), EPSILON);
    assertFalse(response.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT));
  }

  @Test
  void cleanStepPassesAndReportsPass() {
    tracker.addSample(0.1, 300.0);
    tracker.addSample(0.2, 399.0);
    tracker.addSample(0.3, 400.0);

    StepResponse response = tracker.response();
    boolean passed = response.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT);
    assertTrue(passed);
    assertTrue(StepTestReport.describe("Shooter", response, passed).endsWith("PASS"));
  }

  @Test
  void neverSettlingReportsFail() {
    tracker.addSample(0.1, 100.0);

    StepResponse response = tracker.response();
    boolean passed = response.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT);
    assertFalse(passed);
    assertTrue(StepTestReport.describe("Shooter", response, passed).endsWith("FAIL"));
  }

  @Test
  void reportShowsThreeDecimals() {
    StepResponse response = new StepResponse(RAW_REACH_SECONDS, SETTLE_SECONDS, RAW_OVERSHOOT);

    assertEquals(FORMATTED_REPORT, StepTestReport.describe("Elevator", response, true));
  }

  @Test
  void downwardStepCountsOvershootBelowTheTarget() {
    StepResponseTracker down = new StepResponseTracker(1.2, 0.2, TOLERANCE, new LinearError());
    down.addSample(0.1, 0.15);

    assertEquals(0.05, down.response().overshoot(), EPSILON);
  }
}
