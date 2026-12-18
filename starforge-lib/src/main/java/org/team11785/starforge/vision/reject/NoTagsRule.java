package org.team11785.starforge.vision.reject;

import org.team11785.starforge.vision.PoseObservation;

/** A pose with no tags behind it is a placeholder, not a measurement. */
public class NoTagsRule implements RejectionRule {
  @Override
  public boolean rejects(PoseObservation observation) {
    return observation.tagCount() <= 0;
  }

  @Override
  public RejectReason reason() {
    return RejectReason.NO_TAGS;
  }
}
