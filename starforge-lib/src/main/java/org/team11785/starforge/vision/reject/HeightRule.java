package org.team11785.starforge.vision.reject;

import org.team11785.starforge.vision.PoseObservation;

/** The robot drives on the floor, so a pose far above or below it is a bad solve. */
public class HeightRule implements RejectionRule {
  private final double maxHeightErrorMeters;

  public HeightRule(double maxHeightErrorMeters) {
    this.maxHeightErrorMeters = maxHeightErrorMeters;
  }

  @Override
  public boolean rejects(PoseObservation observation) {
    return Math.abs(observation.pose().getZ()) > maxHeightErrorMeters;
  }

  @Override
  public RejectReason reason() {
    return RejectReason.OFF_THE_FLOOR;
  }
}
