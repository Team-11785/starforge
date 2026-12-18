package org.team11785.starforge.vision.trust;

import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.reject.RejectReason;
import org.team11785.starforge.vision.reject.RejectionLimits;
import org.team11785.starforge.vision.reject.RejectionPipeline;
import org.team11785.starforge.vision.reject.StandardRejectionRules;

/**
 * Decides whether a vision pose can be used, and how much to trust it, in one call. Follows the
 * AdvantageKit vision template. It is {@link StandardRejectionRules#geometry} plus {@link
 * DistanceSquaredStdDevModel#withDefaults()}; use those (through {@code VisionPipeline}) for
 * distance, yaw-rate and age checks or different trust.
 */
public final class VisionTrust {
  /** One tag can look the same from two places; above this, the pose may be the wrong one. */
  public static final double MAX_SINGLE_TAG_AMBIGUITY =
      RejectionLimits.defaults().maxSingleTagAmbiguity();

  /** The robot drives on the floor, so a pose this far above or below it is a bad solve. */
  public static final double MAX_HEIGHT_ERROR_METERS =
      RejectionLimits.defaults().maxHeightErrorMeters();

  public static final double LINEAR_STD_DEV_BASELINE_METERS =
      DistanceSquaredStdDevModel.DEFAULT_LINEAR_BASELINE_METERS;

  public static final double ANGULAR_STD_DEV_BASELINE_RADIANS =
      DistanceSquaredStdDevModel.DEFAULT_ANGULAR_BASELINE_RADIANS;

  public static final double MEGATAG_2_LINEAR_FACTOR =
      DistanceSquaredStdDevModel.DEFAULT_MEGATAG_2_LINEAR_FACTOR;

  public static final double MEGATAG_2_ANGULAR_STD_DEV_RADIANS =
      DistanceSquaredStdDevModel.MEGATAG_2_ANGULAR_FACTOR;

  private final RejectionPipeline rejection;
  private final StdDevModel stdDevModel = DistanceSquaredStdDevModel.withDefaults();
  private final VisionStdDevs scratch = new VisionStdDevs();

  public VisionTrust(double fieldLengthMeters, double fieldWidthMeters) {
    rejection =
        StandardRejectionRules.geometry(
            RejectionLimits.defaults(), fieldLengthMeters, fieldWidthMeters);
  }

  public boolean isAccepted(PoseObservation observation) {
    return rejection.firstRejection(observation) == RejectReason.NONE;
  }

  /**
   * @param cameraStdDevFactor above 1 trusts this camera less than the others, below 1 more
   */
  public MeasurementStdDevs standardDeviations(
      PoseObservation observation, double cameraStdDevFactor) {
    stdDevModel.estimate(observation, cameraStdDevFactor, scratch);
    return new MeasurementStdDevs(scratch.linearMeters(), scratch.angularRadians());
  }
}
