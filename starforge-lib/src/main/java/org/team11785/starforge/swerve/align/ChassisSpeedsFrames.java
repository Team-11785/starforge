package org.team11785.starforge.swerve.align;

import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** Turns speeds between the field frame and the robot frame into an existing object. */
public final class ChassisSpeedsFrames {
  private ChassisSpeedsFrames() {}

  public static void toRobotRelative(
      ChassisVelocities fieldSpeeds, Rotation2d robotHeading, ChassisVelocities out) {
    double cos = robotHeading.getCos();
    double sin = robotHeading.getSin();
    double vx = fieldSpeeds.vx;
    double vy = fieldSpeeds.vy;
    out.vx = vx * cos + vy * sin;
    out.vy = -vx * sin + vy * cos;
    out.omega = fieldSpeeds.omega;
  }

  public static void toFieldRelative(
      ChassisVelocities robotSpeeds, Rotation2d robotHeading, ChassisVelocities out) {
    double cos = robotHeading.getCos();
    double sin = robotHeading.getSin();
    double vx = robotSpeeds.vx;
    double vy = robotSpeeds.vy;
    out.vx = vx * cos - vy * sin;
    out.vy = vx * sin + vy * cos;
    out.omega = robotSpeeds.omega;
  }
}
