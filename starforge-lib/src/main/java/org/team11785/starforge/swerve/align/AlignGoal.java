package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;

/**
 * Where an alignment should end, chosen from where the robot is now. Field-relative (blue origin).
 */
public interface AlignGoal {
  Pose2d goal(Pose2d robotPose);
}
