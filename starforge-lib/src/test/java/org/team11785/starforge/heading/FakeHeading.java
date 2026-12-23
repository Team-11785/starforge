package org.team11785.starforge.heading;

import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Twist2d;

/** A heading source the test controls directly. */
class FakeHeading implements HeadingSource {
  Rotation2d heading = Rotation2d.ZERO;
  boolean connected = true;

  @Override
  public Rotation2d headingAt(int sampleIndex, Twist2d wheelTwist) {
    return heading;
  }

  @Override
  public boolean isConnected() {
    return connected;
  }
}
