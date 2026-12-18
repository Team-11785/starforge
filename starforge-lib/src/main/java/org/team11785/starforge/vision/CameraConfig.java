package org.team11785.starforge.vision;

import edu.wpi.first.math.geometry.Transform3d;

/**
 * One AprilTag camera on the robot.
 *
 * @param name the name set on the camera (Limelight web UI or PhotonVision UI); logs go under
 *     {@code Vision/<name>}
 * @param robotToCamera where the camera sits, from the robot center on the floor: x forward, y
 *     left, z up, and its roll/pitch/yaw
 * @param stdDevFactor above 1 trusts this camera less than the others, below 1 more
 * @param extraLatencySeconds latency the camera does not report itself (measure it once with a
 *     spinning robot); subtracted from every timestamp
 */
public record CameraConfig(
    String name, Transform3d robotToCamera, double stdDevFactor, double extraLatencySeconds) {
  private static final double NO_EXTRA_LATENCY_SECONDS = 0.0;

  public CameraConfig(String name, Transform3d robotToCamera, double stdDevFactor) {
    this(name, robotToCamera, stdDevFactor, NO_EXTRA_LATENCY_SECONDS);
  }
}
