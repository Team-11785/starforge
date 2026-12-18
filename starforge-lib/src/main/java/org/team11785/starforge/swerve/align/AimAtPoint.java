package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;

/**
 * Faces a field point, for example a goal to shoot at. The offset turns which side of the robot
 * faces it: 0 is the front, π the back.
 */
public class AimAtPoint implements HeadingTarget {
  private final double targetX;
  private final double targetY;
  private final double facingOffsetRadians;

  public AimAtPoint(Translation2d target, Rotation2d facingOffset) {
    targetX = target.getX();
    targetY = target.getY();
    facingOffsetRadians = facingOffset.getRadians();
  }

  @Override
  public double headingRadians(Pose2d robotPose) {
    return Math.atan2(targetY - robotPose.getY(), targetX - robotPose.getX()) + facingOffsetRadians;
  }
}
