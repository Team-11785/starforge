package org.team11785.starforge.vision.reject;

import org.team11785.starforge.vision.PoseObservation;

/** One reason to drop a vision pose. Rules must not allocate: they run on every frame. */
public interface RejectionRule {
  boolean rejects(PoseObservation observation);

  RejectReason reason();
}
