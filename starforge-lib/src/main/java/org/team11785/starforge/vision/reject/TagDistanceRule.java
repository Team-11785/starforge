package org.team11785.starforge.vision.reject;

import org.team11785.starforge.vision.PoseObservation;

/** Far tags are a few pixels wide; past the limit the corners are too noisy to use. */
public class TagDistanceRule implements RejectionRule {
  private final double maxAverageTagDistanceMeters;

  public TagDistanceRule(double maxAverageTagDistanceMeters) {
    this.maxAverageTagDistanceMeters = maxAverageTagDistanceMeters;
  }

  @Override
  public boolean rejects(PoseObservation observation) {
    return observation.averageTagDistanceMeters() > maxAverageTagDistanceMeters;
  }

  @Override
  public RejectReason reason() {
    return RejectReason.TOO_FAR;
  }
}
