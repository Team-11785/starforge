package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;

/** Which way the robot should face, worked out from where it is. */
public interface HeadingTarget {
  double NOT_TURNING = 0.0;

  /**
   * @return the field heading in radians, counter-clockwise from the blue alliance's +x
   */
  double headingRadians(Pose2d robotPose);

  /**
   * How fast the wanted heading is turning, fed forward so a moving aim does not lag.
   *
   * @return rad/s counter-clockwise; 0 for a heading that does not move by itself
   */
  default double headingRateRadPerSec(Pose2d robotPose) {
    return NOT_TURNING;
  }
}
