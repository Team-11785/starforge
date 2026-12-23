package org.team11785.starforge.field;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;

/**
 * The red side is the blue side seen in a mirror across the center line (2023, 2024 fields): {@code
 * (x, y, θ) → (−x, y, π − θ)}.
 */
public class MirroredFieldSymmetry implements FieldSymmetry {
  @Override
  public Pose2d flip(Pose2d pose) {
    return new Pose2d(flip(pose.getTranslation()), Rotation2d.PI.minus(pose.getRotation()));
  }

  @Override
  public Translation2d flip(Translation2d translation) {
    return new Translation2d(-translation.getX(), translation.getY());
  }
}
