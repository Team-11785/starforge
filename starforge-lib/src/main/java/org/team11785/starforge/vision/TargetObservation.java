package org.team11785.starforge.vision;

import edu.wpi.first.math.geometry.Rotation2d;

/**
 * The angle from the camera to its best target, for aiming straight at a tag without a pose.
 *
 * @param tx horizontal angle, positive to the right in the camera image
 * @param ty vertical angle, positive up in the camera image
 */
public record TargetObservation(Rotation2d tx, Rotation2d ty) {
  public static final TargetObservation NONE =
      new TargetObservation(Rotation2d.kZero, Rotation2d.kZero);
}
