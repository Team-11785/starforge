package org.team11785.starforge.swerve.setpoint;

import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisAccelerations;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * Moves the velocity toward the request only as fast as the tread can grip and the motors can push.
 * The wheels roll instead of slipping, so odometry stays true, and the setpoint does not run ahead
 * of a robot that is free to move, so braking starts when it is asked for. Driving, strafing and
 * turning share the grip and are scaled together, so the robot heads straight for the requested
 * motion.
 */
public class GripLimitedSetpoints implements SetpointPlanner {
  private final Translation2d[] moduleTranslations;
  private final WheelLimits limits;

  public GripLimitedSetpoints(Translation2d[] moduleTranslations, WheelLimits limits) {
    this.moduleTranslations = moduleTranslations.clone();
    this.limits = limits;
  }

  @Override
  public DriveSetpoint plan(
      ChassisVelocities previous, ChassisVelocities requested, double loopSeconds) {
    ChassisVelocities carriedOver = asSeenAfterTurning(previous, loopSeconds);
    ChassisVelocities change = requested.minus(carriedOver);
    ChassisVelocities allowedChange = change.times(allowedShare(carriedOver, change, loopSeconds));
    return new DriveSetpoint(
        carriedOver.plus(allowedChange), accelerationOver(allowedChange, loopSeconds));
  }

  /**
   * The robot's axes turn under a steady motion across the field. Without this, driving straight
   * while spinning would look like an acceleration.
   */
  private static ChassisVelocities asSeenAfterTurning(
      ChassisVelocities velocities, double loopSeconds) {
    return velocities.toRobotRelative(Rotation2d.fromRadians(velocities.omega * loopSeconds));
  }

  /** The part of the change every wheel can deliver this loop. */
  private double allowedShare(
      ChassisVelocities current, ChassisVelocities change, double loopSeconds) {
    double share = 1.0;
    for (Translation2d module : moduleTranslations) {
      share = Math.min(share, allowedShareAt(module, current, change, loopSeconds));
    }
    return share;
  }

  private double allowedShareAt(
      Translation2d module,
      ChassisVelocities current,
      ChassisVelocities change,
      double loopSeconds) {
    double changeX = change.vx - change.omega * module.getY();
    double changeY = change.vy + change.omega * module.getX();
    double currentX = current.vx - current.omega * module.getY();
    double currentY = current.vy + current.omega * module.getX();
    double speed = Math.hypot(currentX, currentY);
    double sizeOfChange = Math.hypot(changeX, changeY);
    double speedGain =
        speed == 0.0 ? sizeOfChange : (changeX * currentX + changeY * currentY) / speed;
    return Math.min(
        shareWithin(limits.gripMetersPerSecSq() * loopSeconds, sizeOfChange),
        shareWithin(limits.motorAccelerationAt(speed) * loopSeconds, speedGain));
  }

  private static double shareWithin(double allowed, double wanted) {
    return wanted <= allowed ? 1.0 : allowed / wanted;
  }

  private static ChassisAccelerations accelerationOver(
      ChassisVelocities change, double loopSeconds) {
    return new ChassisAccelerations(
        change.vx / loopSeconds, change.vy / loopSeconds, change.omega / loopSeconds);
  }
}
