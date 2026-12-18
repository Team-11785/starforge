package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;

/**
 * A simple holonomic robot for closed-loop tests: field-relative velocity follows the command with
 * a first-order lag and an acceleration cap, like a swerve whose modules take a moment to respond.
 */
class HolonomicPlant {
  private final double lagSeconds;
  private final double maxAccelerationMetersPerSecSq;
  private double x;
  private double y;
  private double heading;
  private final ChassisSpeeds velocity;

  HolonomicPlant(
      Pose2d start, ChassisSpeeds startVelocity, double lagSeconds, double maxAcceleration) {
    x = start.getX();
    y = start.getY();
    heading = start.getRotation().getRadians();
    velocity =
        new ChassisSpeeds(
            startVelocity.vxMetersPerSecond,
            startVelocity.vyMetersPerSecond,
            startVelocity.omegaRadiansPerSecond);
    this.lagSeconds = lagSeconds;
    maxAccelerationMetersPerSecSq = maxAcceleration;
  }

  void step(ChassisSpeeds command, double dtSeconds) {
    double ax = (command.vxMetersPerSecond - velocity.vxMetersPerSecond) / lagSeconds;
    double ay = (command.vyMetersPerSecond - velocity.vyMetersPerSecond) / lagSeconds;
    double scale =
        Math.min(1.0, maxAccelerationMetersPerSecSq / Math.max(1e-9, Math.hypot(ax, ay)));
    velocity.vxMetersPerSecond += ax * scale * dtSeconds;
    velocity.vyMetersPerSecond += ay * scale * dtSeconds;
    velocity.omegaRadiansPerSecond +=
        (command.omegaRadiansPerSecond - velocity.omegaRadiansPerSecond) / lagSeconds * dtSeconds;
    x += velocity.vxMetersPerSecond * dtSeconds;
    y += velocity.vyMetersPerSecond * dtSeconds;
    heading += velocity.omegaRadiansPerSecond * dtSeconds;
  }

  Pose2d pose() {
    return new Pose2d(x, y, new Rotation2d(heading));
  }

  ChassisSpeeds velocity() {
    return velocity;
  }
}
