package org.team11785.starforge.vision;

/**
 * Moves a camera timestamp back to when the image was taken. The camera already subtracts the
 * latency it knows about; this subtracts the rest and never lets a frame claim to be from the
 * future, which the pose estimator would otherwise apply to the newest odometry sample.
 */
public class LatencyCompensation {
  private final double extraLatencySeconds;
  private final VisionClock clock;

  public LatencyCompensation(double extraLatencySeconds, VisionClock clock) {
    this.extraLatencySeconds = extraLatencySeconds;
    this.clock = clock;
  }

  public double captureTimestampSeconds(double reportedTimestampSeconds) {
    return Math.min(reportedTimestampSeconds - extraLatencySeconds, clock.nowSeconds());
  }

  /** The same observation when its timestamp needs no change, so the common case allocates none. */
  public PoseObservation compensate(PoseObservation observation) {
    double captured = captureTimestampSeconds(observation.timestampSeconds());
    if (captured == observation.timestampSeconds()) {
      return observation;
    }
    return observation.withTimestampSeconds(captured);
  }
}
