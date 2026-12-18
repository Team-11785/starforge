package org.team11785.starforge.vision.pipeline;

import org.team11785.starforge.vision.LatencyCompensation;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.VisionMeasurementSink;
import org.team11785.starforge.vision.reject.RejectReason;
import org.team11785.starforge.vision.trust.VisionStdDevs;

/**
 * Takes one camera's logged observations through latency compensation and the {@link
 * VisionPipeline}, sends the accepted ones to the estimator and records every outcome. Plain Java
 * so the whole chain is unit tested without a robot.
 */
public class CameraProcessor {
  private final VisionPipeline pipeline;
  private final LatencyCompensation latency;
  private final double stdDevFactor;
  private final VisionMeasurementSink estimator;
  private final VisionStdDevs stdDevs = new VisionStdDevs();

  public CameraProcessor(
      VisionPipeline pipeline,
      LatencyCompensation latency,
      double stdDevFactor,
      VisionMeasurementSink estimator) {
    this.pipeline = pipeline;
    this.latency = latency;
    this.stdDevFactor = stdDevFactor;
    this.estimator = estimator;
  }

  public void process(PoseObservation[] observations, CameraResults results) {
    for (PoseObservation raw : observations) {
      processOne(latency.compensate(raw), results);
    }
  }

  private void processOne(PoseObservation observation, CameraResults results) {
    RejectReason reason = pipeline.evaluate(observation, stdDevFactor, stdDevs);
    if (reason != RejectReason.NONE) {
      results.addRejected(observation.pose(), reason);
      return;
    }
    estimator.addVisionMeasurement(
        observation.pose().toPose2d(), observation.timestampSeconds(), stdDevs.asMatrix());
    results.addAccepted(observation.pose(), stdDevs.linearMeters(), stdDevs.angularRadians());
  }
}
