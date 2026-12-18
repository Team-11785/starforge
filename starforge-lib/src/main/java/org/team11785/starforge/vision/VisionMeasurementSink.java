package org.team11785.starforge.vision;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;

/**
 * Whatever fuses vision poses into the robot's pose estimate. Today that is the swerve odometry's
 * {@code SwerveDrivePoseEstimator}; a better estimator only has to implement this.
 */
public interface VisionMeasurementSink {
  /**
   * @param timestampSeconds when the image was taken, in FPGA time
   * @param stdDevs {@code [x meters, y meters, heading radians]}; the sink must copy, not keep, it
   */
  void addVisionMeasurement(Pose2d visionPose, double timestampSeconds, Matrix<N3, N1> stdDevs);
}
