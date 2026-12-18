package org.team11785.starforge.field;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;

/**
 * The red side is the blue side turned half a circle about the field center (2022, 2025, 2026
 * fields): {@code (x, y, θ) → (L − x, W − y, θ + π)}.
 */
public class RotationalFieldSymmetry implements FieldSymmetry {
  private final double fieldLengthMeters;
  private final double fieldWidthMeters;

  public RotationalFieldSymmetry(double fieldLengthMeters, double fieldWidthMeters) {
    this.fieldLengthMeters = fieldLengthMeters;
    this.fieldWidthMeters = fieldWidthMeters;
  }

  @Override
  public Pose2d flip(Pose2d pose) {
    return new Pose2d(flip(pose.getTranslation()), pose.getRotation().plus(Rotation2d.kPi));
  }

  @Override
  public Translation2d flip(Translation2d translation) {
    return new Translation2d(
        fieldLengthMeters - translation.getX(), fieldWidthMeters - translation.getY());
  }
}
