package org.team11785.starforge.heading;

import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Twist2d;

/** Heading worked out only from how the wheels moved. Needs no gyro, but drifts over time. */
public class EncoderHeading implements HeadingSource {
  private Rotation2d heading = Rotation2d.ZERO;

  @Override
  public Rotation2d headingAt(int sampleIndex, Twist2d wheelTwist) {
    heading = heading.plus(new Rotation2d(wheelTwist.dtheta));
    return heading;
  }

  @Override
  public HeadingDrift drift() {
    return HeadingDrift.WHEEL_ENCODERS;
  }
}
