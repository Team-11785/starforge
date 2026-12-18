package org.team11785.starforge.vision.sim;

import edu.wpi.first.math.geometry.Pose2d;
import org.team11785.starforge.vision.RobotPoseSource;

/** A robot that stays where the test put it. */
class FixedRobotPose implements RobotPoseSource {
  private final Pose2d pose;

  FixedRobotPose(Pose2d pose) {
    this.pose = pose;
  }

  @Override
  public Pose2d robotPose() {
    return pose;
  }
}
