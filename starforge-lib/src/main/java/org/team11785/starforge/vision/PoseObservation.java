package org.team11785.starforge.vision;

import edu.wpi.first.math.geometry.Pose3d;

/**
 * One robot pose a camera measured from the AprilTags it saw.
 *
 * @param timestampSeconds when the image was taken, in FPGA time
 * @param pose where the robot was, in blue-alliance field coordinates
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
