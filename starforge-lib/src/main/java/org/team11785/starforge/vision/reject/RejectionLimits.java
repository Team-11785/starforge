package org.team11785.starforge.vision.reject;

/**
 * The numbers behind the standard rules.
 *
 * @param fieldMarginMeters how far past a wall still counts as on the field
 * @param maxYawRateRadPerSec above this the robot spins too fast for a sharp frame
 * @param maxAgeSeconds older frames are dropped; keep it under the estimator's 1.5 s history
 */
public record RejectionLimits(
    double maxSingleTagAmbiguity,
    double maxHeightErrorMeters,
    double fieldMarginMeters,
    double maxAverageTagDistanceMeters,
    double maxYawRateRadPerSec,
    double maxAgeSeconds) {
  private static final double DEFAULT_MAX_AMBIGUITY = 0.3;
  private static final double DEFAULT_MAX_HEIGHT_ERROR_METERS = 0.75;
  private static final double DEFAULT_FIELD_MARGIN_METERS = 0.0;
  private static final double DEFAULT_MAX_TAG_DISTANCE_METERS = 6.0;
  private static final double DEFAULT_MAX_YAW_RATE_RAD_PER_SEC = 2.0 * Math.PI;
  private static final double DEFAULT_MAX_AGE_SECONDS = 0.5;

  /** Starting values from the AdvantageKit vision template and common team practice. */
  public static RejectionLimits defaults() {
    return new RejectionLimits(
        DEFAULT_MAX_AMBIGUITY,
        DEFAULT_MAX_HEIGHT_ERROR_METERS,
        DEFAULT_FIELD_MARGIN_METERS,
        DEFAULT_MAX_TAG_DISTANCE_METERS,
        DEFAULT_MAX_YAW_RATE_RAD_PER_SEC,
        DEFAULT_MAX_AGE_SECONDS);
  }
}
