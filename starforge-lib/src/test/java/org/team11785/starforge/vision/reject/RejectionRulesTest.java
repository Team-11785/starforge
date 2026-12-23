package org.team11785.starforge.vision.reject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.team11785.starforge.vision.TestObservations.CLEAR_AMBIGUITY;
import static org.team11785.starforge.vision.TestObservations.FIELD_LENGTH_METERS;
import static org.team11785.starforge.vision.TestObservations.FIELD_WIDTH_METERS;
import static org.team11785.starforge.vision.TestObservations.MID_X_METERS;
import static org.team11785.starforge.vision.TestObservations.MID_Y_METERS;
import static org.team11785.starforge.vision.TestObservations.ONE_METER;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.FakeVisionClock;
import org.team11785.starforge.vision.FakeYawRate;
import org.team11785.starforge.vision.TestObservations;

class RejectionRulesTest {
  private static final double HALF_LENGTH_METERS = FIELD_LENGTH_METERS / 2.0;
  private static final double HALF_WIDTH_METERS = FIELD_WIDTH_METERS / 2.0;
  private static final double MAX_AMBIGUITY = 0.3;
  private static final double MAX_HEIGHT_METERS = 0.75;
  private static final double MARGIN_METERS = 0.5;
  private static final double MAX_DISTANCE_METERS = 4.0;
  private static final double MAX_YAW_RATE = 3.0;
  private static final double MAX_AGE_SECONDS = 0.5;

  private final FakeVisionClock clock = new FakeVisionClock(TestObservations.TIMESTAMP_SECONDS);
  private final FakeYawRate yawRate = new FakeYawRate();

  @Test
  void noTagsIsRejected() {
    assertTrue(
        new NoTagsRule().rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, 0, 0, 0, 1)));
    assertFalse(new NoTagsRule().rejects(TestObservations.clear()));
  }

  @Test
  void ambiguityOnlyMattersForOneTag() {
    AmbiguityRule rule = new AmbiguityRule(MAX_AMBIGUITY);

    assertTrue(rule.rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, 0, 0.5, 1, 1)));
    assertFalse(rule.rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, 0, 0.5, 2, 1)));
    assertFalse(
        rule.rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, 0, MAX_AMBIGUITY, 1, 1)));
  }

  @Test
  void heightAboveOrBelowTheFloorIsRejected() {
    HeightRule rule = new HeightRule(MAX_HEIGHT_METERS);

    assertTrue(rule.rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, 1.0, 0, 2, 1)));
    assertTrue(rule.rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, -1.0, 0, 2, 1)));
    assertFalse(rule.rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, 0.7, 0, 2, 1)));
  }

  @Test
  void fieldBoundsAllowTheMarginOnly() {
    FieldBoundsRule rule =
        new FieldBoundsRule(FIELD_LENGTH_METERS, FIELD_WIDTH_METERS, MARGIN_METERS);

    assertFalse(
        rule.rejects(TestObservations.of(-HALF_LENGTH_METERS - 0.4, MID_Y_METERS, 0, 0, 2, 1)));
    assertTrue(
        rule.rejects(TestObservations.of(-HALF_LENGTH_METERS - 0.6, MID_Y_METERS, 0, 0, 2, 1)));
    assertTrue(
        rule.rejects(TestObservations.of(MID_X_METERS, HALF_WIDTH_METERS + 0.6, 0, 0, 2, 1)));
  }

  @Test
  void farTagsAreRejected() {
    TagDistanceRule rule = new TagDistanceRule(MAX_DISTANCE_METERS);

    assertTrue(rule.rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, 0, 0, 2, 4.5)));
    assertFalse(rule.rejects(TestObservations.of(MID_X_METERS, MID_Y_METERS, 0, 0, 2, 4.0)));
  }

  @Test
  void spinningFastEitherWayIsRejected() {
    YawRateRule rule = new YawRateRule(yawRate, MAX_YAW_RATE);

    yawRate.set(-4.0);
    assertTrue(rule.rejects(TestObservations.clear()));
    yawRate.set(2.0);
    assertFalse(rule.rejects(TestObservations.clear()));
  }

  @Test
  void oldFramesAreStale() {
    StaleRule rule = new StaleRule(clock, MAX_AGE_SECONDS);

    clock.set(TestObservations.TIMESTAMP_SECONDS + 0.4);
    assertFalse(rule.rejects(TestObservations.clear()));
    clock.set(TestObservations.TIMESTAMP_SECONDS + 0.6);
    assertTrue(rule.rejects(TestObservations.clear()));
  }

  @Test
  void pipelineReportsTheFirstFailingRuleInOrder() {
    RejectionPipeline pipeline = standardPipeline();
    yawRate.set(10.0);

    RejectReason reason =
        pipeline.firstRejection(TestObservations.of(MID_X_METERS, MID_Y_METERS, 2.0, 0.9, 1, 9.0));

    assertEquals(RejectReason.AMBIGUOUS, reason);
  }

  @Test
  void pipelineAcceptsAClearPose() {
    assertEquals(RejectReason.NONE, standardPipeline().firstRejection(TestObservations.clear()));
  }

  @Test
  void pipelineNamesEachReason() {
    RejectionPipeline pipeline = standardPipeline();

    assertEquals(
        RejectReason.OFF_THE_FLOOR,
        pipeline.firstRejection(
            TestObservations.of(MID_X_METERS, MID_Y_METERS, 2.0, CLEAR_AMBIGUITY, 1, ONE_METER)));
    assertEquals(
        RejectReason.OUT_OF_FIELD,
        pipeline.firstRejection(
            TestObservations.of(
                -FIELD_LENGTH_METERS, MID_Y_METERS, 0, CLEAR_AMBIGUITY, 1, ONE_METER)));
    assertEquals(
        RejectReason.TOO_FAR,
        pipeline.firstRejection(
            TestObservations.of(MID_X_METERS, MID_Y_METERS, 0, CLEAR_AMBIGUITY, 1, 9.0)));
  }

  private RejectionPipeline standardPipeline() {
    return StandardRejectionRules.all(
        RejectionLimits.defaults(), FIELD_LENGTH_METERS, FIELD_WIDTH_METERS, yawRate, clock);
  }
}
