package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;

/** Which way the robot should face, worked out from where it is. */
public interface HeadingTarget {
  /**
   * @return the field heading in radians, counter-clockwise from the blue alliance's +x
   */
  double headingRadians(Pose2d robotPose);
}
