package org.team11785.starforge.vision.trust;

import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;

/**
 * {@code σ = baseline · d² / n · trust(type) · camera}: pixel error grows the pose error with the
 * square of the tag distance {@code d}, and each of the {@code n} tags adds an independent look.
 * MegaTag2, multi-tag and single-tag solves each get their own {@link ObservationTrust}.
 */
public class DistanceSquaredStdDevModel implements StdDevModel {
  /** Position std dev for one tag seen from 1 m away. */
  public static final double DEFAULT_LINEAR_BASELINE_METERS = 0.02;

  /** Heading std dev for one tag seen from 1 m away. */
  public static final double DEFAULT_ANGULAR_BASELINE_RADIANS = 0.06;

  /** MegaTag2 is steadier than a full 3D solve because it is handed the heading... */
  public static final double DEFAULT_MEGATAG_2_LINEAR_FACTOR = 0.5;

  /** ...and so it measures nothing about the heading. */
  public static final double MEGATAG_2_ANGULAR_FACTOR = Double.POSITIVE_INFINITY;

  private static final double UNSCALED = 1.0;
  private static final int SINGLE_TAG = 1;

  private final double linearBaselineMeters;
  private final double angularBaselineRadians;
  private final ObservationTrust megaTag2;
  private final ObservationTrust multiTag;
  private final ObservationTrust singleTag;

  /**
   * @param linearBaselineMeters position std dev for one tag seen from 1 m away
   * @param angularBaselineRadians heading std dev for one tag seen from 1 m away
   */
  public DistanceSquaredStdDevModel(
      double linearBaselineMeters,
      double angularBaselineRadians,
      ObservationTrust megaTag2,
      ObservationTrust multiTag,
      ObservationTrust singleTag) {
    this.linearBaselineMeters = linearBaselineMeters;
    this.angularBaselineRadians = angularBaselineRadians;
    this.megaTag2 = megaTag2;
    this.multiTag = multiTag;
    this.singleTag = singleTag;
  }

  /** The AdvantageKit vision template's numbers: MegaTag2 trusted twice as much for position. */
  public static DistanceSquaredStdDevModel withDefaults() {
    ObservationTrust plain = new ObservationTrust(UNSCALED, UNSCALED);
    return new DistanceSquaredStdDevModel(
        DEFAULT_LINEAR_BASELINE_METERS,
        DEFAULT_ANGULAR_BASELINE_RADIANS,
        new ObservationTrust(DEFAULT_MEGATAG_2_LINEAR_FACTOR, MEGATAG_2_ANGULAR_FACTOR),
        plain,
        plain);
  }

  @Override
  public void estimate(PoseObservation observation, double cameraStdDevFactor, VisionStdDevs out) {
    double scale = distanceAndTagScale(observation) * cameraStdDevFactor;
    ObservationTrust trust = trustFor(observation);
    out.set(
        scaled(linearBaselineMeters, scale, trust.linearFactor()),
        scaled(angularBaselineRadians, scale, trust.angularFactor()));
  }

  /** An infinite factor stays infinite even for a tag at zero distance, where 0 · ∞ is NaN. */
  private static double scaled(double baseline, double scale, double factor) {
    if (Double.isInfinite(factor)) {
      return factor;
    }
    return baseline * scale * factor;
  }

  private static double distanceAndTagScale(PoseObservation observation) {
    double distanceMeters = observation.averageTagDistanceMeters();
    return distanceMeters * distanceMeters / observation.tagCount();
  }

  private ObservationTrust trustFor(PoseObservation observation) {
    if (observation.type() == PoseObservationType.MEGATAG_2) {
      return megaTag2;
    }
    return observation.tagCount() > SINGLE_TAG ? multiTag : singleTag;
  }
}
