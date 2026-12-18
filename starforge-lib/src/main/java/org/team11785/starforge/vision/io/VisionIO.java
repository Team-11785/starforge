package org.team11785.starforge.vision.io;

/**
 * One camera that sees AprilTags and estimates where the robot is. The default reports nothing,
 * which is what replay (inputs come from the log) and a robot without the camera need.
 */
public interface VisionIO {
  default void updateInputs(VisionIOInputs inputs) {}
}
