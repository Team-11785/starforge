package org.team11785.starforge.swerve.odometry;

import org.team11785.starforge.heading.HeadingSource;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Twist2d;

/** A gyro the test turns by hand. */
class SettableHeading implements HeadingSource {
  Rotation2d heading = Rotation2d.ZERO;

  @Override
  public Rotation2d headingAt(int sampleIndex, Twist2d wheelTwist) {
    return heading;
  }
}
