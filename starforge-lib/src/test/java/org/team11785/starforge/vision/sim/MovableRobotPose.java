package org.team11785.starforge.vision.sim;

import org.team11785.starforge.vision.RobotPoseSource;
import org.wpilib.math.geometry.Pose2d;

/** A robot the test moves by hand. */
class MovableRobotPose implements RobotPoseSource {
  Pose2d pose;

  MovableRobotPose(Pose2d pose) {
    this.pose = pose;
  }

  @Override
  public Pose2d robotPose() {
    return pose;
  }
}
