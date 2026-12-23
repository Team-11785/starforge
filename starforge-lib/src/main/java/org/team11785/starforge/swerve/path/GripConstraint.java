package org.team11785.starforge.swerve.path;

import org.team11785.starforge.swerve.setpoint.WheelLimits;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.trajectory.constraint.TrajectoryConstraint;

/**
 * Keeps a path inside the friction circle: the grip a corner takes is not there for speeding up or
 * braking. Going round a curve costs {@code v² · curvature}, so tight corners are taken slowly and
 * straights as fast as the motors push.
 */
class GripConstraint implements TrajectoryConstraint {
  /**
   * The most of the grip a corner may take. The rest always stays for speeding up and braking: with
   * none left, WPILib's generator cannot get away from the corner and crawls or gives up.
   */
  private static final double MOST_FOR_CORNERING = 0.9;

  private static final double ALWAYS_LEFT =
      Math.sqrt(1.0 - MOST_FOR_CORNERING * MOST_FOR_CORNERING);

  private final WheelLimits limits;

  GripConstraint(WheelLimits limits) {
    this.limits = limits;
  }

  @Override
  public double getMaxVelocity(Pose2d pose, double curvature, double velocity) {
    double corneringSpeed =
        curvature == 0.0
            ? Double.POSITIVE_INFINITY
            : Math.sqrt(MOST_FOR_CORNERING * limits.gripMetersPerSecSq() / Math.abs(curvature));
    return Math.min(limits.topSpeedMetersPerSec(), corneringSpeed);
  }

  @Override
  public MinMax getMinMaxAcceleration(Pose2d pose, double curvature, double velocity) {
    double grip = limits.gripMetersPerSecSq();
    double cornering = velocity * velocity * curvature;
    double gripLeft =
        Math.max(ALWAYS_LEFT * grip, Math.sqrt(Math.max(0.0, grip * grip - cornering * cornering)));
    return new MinMax(-gripLeft, Math.min(gripLeft, limits.motorAccelerationAt(velocity)));
  }
}
