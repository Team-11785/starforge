package org.team11785.starforge.vision.trust;

import edu.wpi.first.math.geometry.Pose3d;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;

/**
 * Decides whether a vision pose can be used, and how much to trust it. Follows the AdvantageKit
 * vision template: drop poses that can't be right, then trust the rest less the farther away the
 * tags are and more the more tags were seen.
 */
public final class VisionTrust {
  /** One tag can look the same from two places; above this, the pose may be the wrong one. */
  public static final double MAX_SINGLE_TAG_AMBIGUITY = 0.3;

  /** The robot drives on the floor, so a pose this far above or below it is a bad solve. */
  public static final double MAX_HEIGHT_ERROR_METERS = 0.75;

  /** Position std dev for one tag seen from 1 m away. */
  public static final double LINEAR_STD_DEV_BASELINE_METERS = 0.02;

  /** Heading std dev for one tag seen from 1 m away. */
  public static final double ANGULAR_STD_DEV_BASELINE_RADIANS = 0.06;

  /** MegaTag2 is steadier than a full 3D solve because it is handed the heading. */
  public static final double MEGATAG_2_LINEAR_FACTOR = 0.5;

  /** MegaTag2 was given the heading, so it measures nothing about it. */
  public static final double MEGATAG_2_ANGULAR_STD_DEV_RADIANS = Double.POSITIVE_INFINITY;

  private static final int SINGLE_TAG = 1;
  private static final double FIELD_EDGE_METERS = 0.0;

  private final double fieldLengthMeters;
  private final double fieldWidthMeters;

  public VisionTrust(double fieldLengthMeters, double fieldWidthMeters) {
    this.fieldLengthMeters = fieldLengthMeters;
    this.fieldWidthMeters = fieldWidthMeters;
  }

  public boolean isAccepted(PoseObservation observation) {
    return observation.tagCount() > 0
        && !isAmbiguousSingleTag(observation)
        && isOnTheFloor(observation.pose())
        && isOnTheField(observation.pose());
  }

  /**
   * @param cameraStdDevFactor above 1 trusts this camera less than the others, below 1 more
   */
  public MeasurementStdDevs standardDeviations(
      PoseObservation observation, double cameraStdDevFactor) {
    double scale = distanceAndTagScale(observation) * cameraStdDevFactor;
    double linearMeters = LINEAR_STD_DEV_BASELINE_METERS * scale;
    if (observation.type() == PoseObservationType.MEGATAG_2) {
      return new MeasurementStdDevs(
          linearMeters * MEGATAG_2_LINEAR_FACTOR, MEGATAG_2_ANGULAR_STD_DEV_RADIANS);
    }
    return new MeasurementStdDevs(linearMeters, ANGULAR_STD_DEV_BASELINE_RADIANS * scale);
  }

  /** Error grows with the square of the distance and shrinks with every extra tag. */
  private static double distanceAndTagScale(PoseObservation observation) {
    double distanceMeters = observation.averageTagDistanceMeters();
    return distanceMeters * distanceMeters / observation.tagCount();
  }

  private static boolean isAmbiguousSingleTag(PoseObservation observation) {
    return observation.tagCount() == SINGLE_TAG
        && observation.ambiguity() > MAX_SINGLE_TAG_AMBIGUITY;
  }

  private static boolean isOnTheFloor(Pose3d pose) {
    return Math.abs(pose.getZ()) <= MAX_HEIGHT_ERROR_METERS;
  }

  private boolean isOnTheField(Pose3d pose) {
    return isBetween(pose.getX(), fieldLengthMeters) && isBetween(pose.getY(), fieldWidthMeters);
  }

  private static boolean isBetween(double valueMeters, double maxMeters) {
    return valueMeters >= FIELD_EDGE_METERS && valueMeters <= maxMeters;
  }
}
