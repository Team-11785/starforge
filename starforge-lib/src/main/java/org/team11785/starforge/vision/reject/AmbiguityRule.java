package org.team11785.starforge.vision.reject;

import org.team11785.starforge.vision.PoseObservation;

/**
 * One tag can look the same from two places. Above the limit the pose may be the wrong one. With
 * two or more tags the solve has no such flip, so only single-tag poses are checked.
 */
public class AmbiguityRule implements RejectionRule {
  private static final int SINGLE_TAG = 1;

  private final double maxAmbiguity;

  public AmbiguityRule(double maxAmbiguity) {
    this.maxAmbiguity = maxAmbiguity;
  }

  @Override
  public boolean rejects(PoseObservation observation) {
    return observation.tagCount() == SINGLE_TAG && observation.ambiguity() > maxAmbiguity;
  }

  @Override
  public RejectReason reason() {
    return RejectReason.AMBIGUOUS;
  }
}
