package org.team11785.starforge.vision;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;

/** Builds poses for vision tests: a clear single-tag pose in mid-field, then one thing changed. */
public final class TestObservations {
  public static final double FIELD_LENGTH_METERS = 16.541;
  public static final double FIELD_WIDTH_METERS = 8.069;
  public static final double TIMESTAMP_SECONDS = 10.0;
  public static final double MID_X_METERS = 8.0;
  public static final double MID_Y_METERS = 4.0;
  public static final double CLEAR_AMBIGUITY = 0.05;
  public static final double ONE_METER = 1.0;

  private TestObservations() {}

  public static PoseObservation clear() {
    return of(MID_X_METERS, MID_Y_METERS, 0.0, CLEAR_AMBIGUITY, 1, ONE_METER);
  }

  public static PoseObservation of(
      double xMeters,
      double yMeters,
      double zMeters,
      double ambiguity,
      int tagCount,
      double distanceMeters) {
    return new PoseObservation(
        TIMESTAMP_SECONDS,
        new Pose3d(xMeters, yMeters, zMeters, Rotation3d.kZero),
        ambiguity,
        tagCount,
        distanceMeters,
        PoseObservationType.PHOTONVISION);
  }

  public static PoseObservation typed(PoseObservationType type, int tagCount, double distance) {
    return new PoseObservation(
        TIMESTAMP_SECONDS,
        new Pose3d(MID_X_METERS, MID_Y_METERS, 0.0, Rotation3d.kZero),
        CLEAR_AMBIGUITY,
        tagCount,
        distance,
        type);
  }

  public static PoseObservation at(double timestampSeconds) {
    return clear().withTimestampSeconds(timestampSeconds);
  }
}
