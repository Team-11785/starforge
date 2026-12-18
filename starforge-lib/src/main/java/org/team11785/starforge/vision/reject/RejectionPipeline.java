package org.team11785.starforge.vision.reject;

import java.util.List;
import org.team11785.starforge.vision.PoseObservation;

/** Runs rules in order and reports the first one that drops the pose. */
public class RejectionPipeline {
  private final RejectionRule[] rules;

  public RejectionPipeline(List<RejectionRule> rulesInOrder) {
    rules = rulesInOrder.toArray(new RejectionRule[0]);
  }

  /**
   * @return {@link RejectReason#NONE} when every rule lets the pose through
   */
  public RejectReason firstRejection(PoseObservation observation) {
    for (RejectionRule rule : rules) {
      if (rule.rejects(observation)) {
        return rule.reason();
      }
    }
    return RejectReason.NONE;
  }
}
