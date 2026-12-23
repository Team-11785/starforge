package org.team11785.starforge.swerve.path;

import java.util.List;
import org.team11785.starforge.swerve.setpoint.WheelLimits;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;

/** A path with a corner in it, and wheels to drive it with. */
final class PathTestShapes {
  static final WheelLimits LIMITS = new WheelLimits(8.0, 4.0, 0.1);
  static final PathShape CORNER =
      PathShape.between(
          new Pose2d(0.0, 0.0, Rotation2d.ZERO),
          List.of(new Translation2d(3.0, 0.0)),
          new Pose2d(3.5, 3.0, Rotation2d.CCW_PI_2));

  private PathTestShapes() {}
}
