package org.team11785.starforge.field;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Translation2d;

/**
 * How the red half of the field mirrors the blue half. Flipping twice gives back the original pose,
 * so the same call turns blue into red and red into blue.
 */
public interface FieldSymmetry {
  Pose2d flip(Pose2d pose);

  Translation2d flip(Translation2d translation);
}
