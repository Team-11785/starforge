package org.team11785.starforge.vision;

import edu.wpi.first.math.geometry.Rotation2d;

/** The robot's field heading, which a Limelight needs for MegaTag2. */
public interface RobotYawSource {
  Rotation2d robotYaw();
}
