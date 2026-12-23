package org.team11785.starforge.field;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;

/**
 * The red side is the blue side turned half a circle about the field center (2022, 2025, 2026
 * fields): {@code (x, y, θ) → (−x, −y, θ + π)}.
 */
public class RotationalFieldSymmetry implements FieldSymmetry {
  @Override
  public Pose2d flip(Pose2d pose) {
    return new Pose2d(flip(pose.getTranslation()), pose.getRotation().plus(Rotation2d.PI));
  }

  @Override
  public Translation2d flip(Translation2d translation) {
    return translation.unaryMinus();
  }
}
