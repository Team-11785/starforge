package org.team11785.starforge.vision.reject;

import java.util.List;
import org.team11785.starforge.vision.VisionClock;
import org.team11785.starforge.vision.YawRateSource;

/** Builds the usual rule list. Cheap checks run first; the order sets the logged reason. */
public final class StandardRejectionRules {
  private StandardRejectionRules() {}

  /** The geometry checks alone: no clock or gyro needed. */
  public static RejectionPipeline geometry(
      RejectionLimits limits, double fieldLengthMeters, double fieldWidthMeters) {
    return new RejectionPipeline(geometryRules(limits, fieldLengthMeters, fieldWidthMeters));
  }

  /** Geometry plus distance, yaw rate and age. */
  public static RejectionPipeline all(
      RejectionLimits limits,
      double fieldLengthMeters,
      double fieldWidthMeters,
      YawRateSource yawRate,
      VisionClock clock) {
    return new RejectionPipeline(
        List.of(
            new NoTagsRule(),
            new StaleRule(clock, limits.maxAgeSeconds()),
            new AmbiguityRule(limits.maxSingleTagAmbiguity()),
            new HeightRule(limits.maxHeightErrorMeters()),
            new FieldBoundsRule(fieldLengthMeters, fieldWidthMeters, limits.fieldMarginMeters()),
            new TagDistanceRule(limits.maxAverageTagDistanceMeters()),
            new YawRateRule(yawRate, limits.maxYawRateRadPerSec())));
  }

  private static List<RejectionRule> geometryRules(
      RejectionLimits limits, double fieldLengthMeters, double fieldWidthMeters) {
    return List.of(
        new NoTagsRule(),
        new AmbiguityRule(limits.maxSingleTagAmbiguity()),
        new HeightRule(limits.maxHeightErrorMeters()),
        new FieldBoundsRule(fieldLengthMeters, fieldWidthMeters, limits.fieldMarginMeters()));
  }
}
