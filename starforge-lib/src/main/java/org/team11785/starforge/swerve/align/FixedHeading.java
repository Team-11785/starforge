package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;

/** Always the same field heading. */
public class FixedHeading implements HeadingTarget {
  private final double headingRadians;

  public FixedHeading(Rotation2d heading) {
    headingRadians = heading.getRadians();
  }

  @Override
  public double headingRadians(Pose2d robotPose) {
    return headingRadians;
  }
}
