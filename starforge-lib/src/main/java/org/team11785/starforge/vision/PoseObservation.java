package org.team11785.starforge.vision;

import org.wpilib.math.geometry.Pose3d;

/**
 * One robot pose a camera measured from the AprilTags it saw.
 *
 * @param timestampSeconds when the image was taken, in WPILib time (seconds)
 * @param pose where the robot was, in the field frame (origin at the field center, +X toward the
 *     blue wall)
 * @param ambiguity 0 (certain) to 1 (could be either of two poses); only means something for one
 *     tag
 */
public record PoseObservation(
    double timestampSeconds,
    Pose3d pose,
    double ambiguity,
    int tagCount,
    double averageTagDistanceMeters,
    PoseObservationType type) {

  public PoseObservation withTimestampSeconds(double newTimestampSeconds) {
    return new PoseObservation(
        newTimestampSeconds, pose, ambiguity, tagCount, averageTagDistanceMeters, type);
  }
}
