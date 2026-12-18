package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;

/** Turns speeds between the field frame and the robot frame into an existing object. */
public final class ChassisSpeedsFrames {
  private ChassisSpeedsFrames() {}

  public static void toRobotRelative(
      ChassisSpeeds fieldSpeeds, Rotation2d robotHeading, ChassisSpeeds out) {
    double cos = robotHeading.getCos();
    double sin = robotHeading.getSin();
    double vx = fieldSpeeds.vxMetersPerSecond;
    double vy = fieldSpeeds.vyMetersPerSecond;
    out.vxMetersPerSecond = vx * cos + vy * sin;
    out.vyMetersPerSecond = -vx * sin + vy * cos;
    out.omegaRadiansPerSecond = fieldSpeeds.omegaRadiansPerSecond;
  }

  public static void toFieldRelative(
      ChassisSpeeds robotSpeeds, Rotation2d robotHeading, ChassisSpeeds out) {
    double cos = robotHeading.getCos();
    double sin = robotHeading.getSin();
    double vx = robotSpeeds.vxMetersPerSecond;
    double vy = robotSpeeds.vyMetersPerSecond;
    out.vxMetersPerSecond = vx * cos - vy * sin;
    out.vyMetersPerSecond = vx * sin + vy * cos;
    out.omegaRadiansPerSecond = robotSpeeds.omegaRadiansPerSecond;
  }
}
