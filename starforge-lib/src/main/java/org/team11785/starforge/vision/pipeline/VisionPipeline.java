package org.team11785.starforge.vision.pipeline;

import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.reject.RejectReason;
import org.team11785.starforge.vision.reject.RejectionPipeline;
import org.team11785.starforge.vision.trust.MeasurementUse;
import org.team11785.starforge.vision.trust.StdDevModel;
import org.team11785.starforge.vision.trust.VisionStdDevs;

/** Reject, then weigh, then keep only the parts of the pose that count. Allocates nothing. */
public class VisionPipeline {
  private final RejectionPipeline rejection;
  private final StdDevModel stdDevModel;
  private final MeasurementUse use;

  public VisionPipeline(RejectionPipeline rejection, StdDevModel stdDevModel, MeasurementUse use) {
    this.rejection = rejection;
    this.stdDevModel = stdDevModel;
    this.use = use;
  }

  /**
   * @param out filled only when the pose is accepted
   * @return {@link RejectReason#NONE} when the pose should go to the estimator
   */
  public RejectReason evaluate(
      PoseObservation observation, double cameraStdDevFactor, VisionStdDevs out) {
    RejectReason reason = rejection.firstRejection(observation);
    if (reason == RejectReason.NONE) {
      stdDevModel.estimate(observation, cameraStdDevFactor, out);
      use.restrict(out);
    }
    return reason;
  }
}
