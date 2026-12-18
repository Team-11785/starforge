package org.team11785.starforge.vision;

import edu.wpi.first.math.geometry.Pose2d;

/** Where the robot really is. A simulated camera renders the tags it would see from there. */
public interface RobotPoseSource {
  Pose2d robotPose();
}
