package org.team11785.starforge.vision.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.FakeVisionClock;
import org.team11785.starforge.vision.FakeYawRate;
import org.team11785.starforge.vision.LatencyCompensation;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.RecordingSink;
import org.team11785.starforge.vision.TestObservations;
import org.team11785.starforge.vision.reject.RejectReason;
import org.team11785.starforge.vision.reject.RejectionLimits;
import org.team11785.starforge.vision.reject.StandardRejectionRules;
import org.team11785.starforge.vision.trust.DistanceSquaredStdDevModel;
import org.team11785.starforge.vision.trust.TranslationOnlyUse;

class CameraProcessorTest {
  private static final double EXTRA_LATENCY_SECONDS = 0.02;
  private static final double CAMERA_FACTOR = 1.5;
  private static final double EPSILON = 1e-12;

  private final FakeVisionClock clock = new FakeVisionClock(TestObservations.TIMESTAMP_SECONDS);
  private final FakeYawRate yawRate = new FakeYawRate();
  private final RecordingSink sink = new RecordingSink();
  private final CameraResults results = new CameraResults();
  private final CameraProcessor processor =
      new CameraProcessor(
          new VisionPipeline(
              StandardRejectionRules.all(
                  RejectionLimits.defaults(),
                  TestObservations.FIELD_LENGTH_METERS,
                  TestObservations.FIELD_WIDTH_METERS,
                  yawRate,
                  clock),
              DistanceSquaredStdDevModel.withDefaults(),
              new TranslationOnlyUse()),
          new LatencyCompensation(EXTRA_LATENCY_SECONDS, clock),
          CAMERA_FACTOR,
          sink);

  @Test
  void sendsAcceptedPosesWithCompensatedTimeAndStdDevs() {
    processor.process(new PoseObservation[] {TestObservations.clear()}, results);

    assertEquals(1, sink.poses.size());
    assertEquals(
        TestObservations.TIMESTAMP_SECONDS - EXTRA_LATENCY_SECONDS,
        sink.timestamps.get(0),
        EPSILON);
    double expectedLinear =
        DistanceSquaredStdDevModel.DEFAULT_LINEAR_BASELINE_METERS * CAMERA_FACTOR;
    assertEquals(expectedLinear, sink.stdDevs.get(0)[0], EPSILON);
    assertTrue(Double.isInfinite(sink.stdDevs.get(0)[2]));
    assertEquals(3, results.stdDevsFlattened().length);
  }

  @Test
  void recordsRejectionsWithTheirReason() {
    PoseObservation offField =
        TestObservations.of(
            -TestObservations.FIELD_LENGTH_METERS, TestObservations.MID_Y_METERS, 0.0, 0.0, 2, 1.0);

    processor.process(new PoseObservation[] {offField, TestObservations.clear()}, results);

    assertEquals(1, sink.poses.size());
    assertEquals(1, results.rejected().size());
    assertEquals(RejectReason.OUT_OF_FIELD, results.rejectReasons().get(0));
    assertEquals(1, results.accepted().size());
  }

  @Test
  void clearEmptiesTheResults() {
    processor.process(new PoseObservation[] {TestObservations.clear()}, results);
    results.clear();

    assertEquals(0, results.accepted().size());
    assertEquals(0, results.stdDevsFlattened().length);
  }
}
