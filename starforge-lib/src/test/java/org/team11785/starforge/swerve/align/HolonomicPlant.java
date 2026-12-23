package org.team11785.starforge.swerve.align;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * A simple holonomic robot for closed-loop tests: field-relative velocity follows the command with
 * a first-order lag and an acceleration cap, like a swerve whose modules take a moment to respond.
 */
public class HolonomicPlant {
  private final double lagSeconds;
  private final double maxAccelerationMetersPerSecSq;
  private double x;
  private double y;
  private double heading;
  private final ChassisVelocities velocity;

  public HolonomicPlant(
      Pose2d start, ChassisVelocities startVelocity, double lagSeconds, double maxAcceleration) {
    x = start.getX();
    y = start.getY();
    heading = start.getRotation().getRadians();
    velocity = new ChassisVelocities(startVelocity.vx, startVelocity.vy, startVelocity.omega);
    this.lagSeconds = lagSeconds;
    maxAccelerationMetersPerSecSq = maxAcceleration;
  }

  public void step(ChassisVelocities command, double dtSeconds) {
    double ax = (command.vx - velocity.vx) / lagSeconds;
    double ay = (command.vy - velocity.vy) / lagSeconds;
    double scale =
        Math.min(1.0, maxAccelerationMetersPerSecSq / Math.max(1e-9, Math.hypot(ax, ay)));
    velocity.vx += ax * scale * dtSeconds;
    velocity.vy += ay * scale * dtSeconds;
    velocity.omega += (command.omega - velocity.omega) / lagSeconds * dtSeconds;
    x += velocity.vx * dtSeconds;
    y += velocity.vy * dtSeconds;
    heading += velocity.omega * dtSeconds;
  }

  public Pose2d pose() {
    return new Pose2d(x, y, new Rotation2d(heading));
  }

  public ChassisVelocities velocity() {
    return velocity;
  }
}
