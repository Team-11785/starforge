package org.team11785.starforge.field;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;

/**
 * The red side is the blue side seen in a mirror across the center line (2023, 2024 fields): {@code
 * (x, y, θ) → (L − x, y, π − θ)}.
 */
public class MirroredFieldSymmetry implements FieldSymmetry {
  private final double fieldLengthMeters;

  public MirroredFieldSymmetry(double fieldLengthMeters) {
    this.fieldLengthMeters = fieldLengthMeters;
  }

  @Override
  public Pose2d flip(Pose2d pose) {
    return new Pose2d(flip(pose.getTranslation()), Rotation2d.kPi.minus(pose.getRotation()));
  }

  @Override
  public Translation2d flip(Translation2d translation) {
    return new Translation2d(fieldLengthMeters - translation.getX(), translation.getY());
  }
}
