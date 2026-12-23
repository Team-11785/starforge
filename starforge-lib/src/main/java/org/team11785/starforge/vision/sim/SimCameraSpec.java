package org.team11785.starforge.vision.sim;

import org.wpilib.math.util.UnitConversions;

/**
 * What the simple tag sim camera can see and how noisy it is.
 *
 * @param noiseAtOneMeterMeters position noise (one std dev) for one tag seen from 1 m; it grows
 *     with the square of the distance and shrinks with the tag count, like the trust model expects
 * @param headingNoiseAtOneMeterRadians the same for heading
 * @param singleTagAmbiguity the ambiguity reported for a single-tag pose
 */
public record SimCameraSpec(
    double horizontalFovRadians,
    double verticalFovRadians,
    double maxDistanceMeters,
    double noiseAtOneMeterMeters,
    double headingNoiseAtOneMeterRadians,
    double singleTagAmbiguity,
    double latencySeconds) {
  private static final double LIMELIGHT_HORIZONTAL_FOV_DEGREES = 63.3;
  private static final double LIMELIGHT_VERTICAL_FOV_DEGREES = 49.7;
  private static final double TYPICAL_MAX_DISTANCE_METERS = 6.0;
  private static final double TYPICAL_NOISE_AT_ONE_METER_METERS = 0.01;
  private static final double TYPICAL_HEADING_NOISE_AT_ONE_METER_RADIANS = 0.02;
  private static final double TYPICAL_AMBIGUITY = 0.05;
  private static final double TYPICAL_LATENCY_SECONDS = 0.03;

  /** Roughly a Limelight 3 at its default resolution. */
  public static SimCameraSpec limelightLike() {
    return new SimCameraSpec(
        UnitConversions.degreesToRadians(LIMELIGHT_HORIZONTAL_FOV_DEGREES),
        UnitConversions.degreesToRadians(LIMELIGHT_VERTICAL_FOV_DEGREES),
        TYPICAL_MAX_DISTANCE_METERS,
        TYPICAL_NOISE_AT_ONE_METER_METERS,
        TYPICAL_HEADING_NOISE_AT_ONE_METER_RADIANS,
        TYPICAL_AMBIGUITY,
        TYPICAL_LATENCY_SECONDS);
  }
}
