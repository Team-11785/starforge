package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;

/** Always the same pose. */
public class FixedGoal implements AlignGoal {
  private final Pose2d pose;

  public FixedGoal(Pose2d pose) {
    this.pose = pose;
  }

  @Override
  public Pose2d goal(Pose2d robotPose) {
    return pose;
  }
}
