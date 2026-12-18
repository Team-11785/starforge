package org.team11785.starforge.simulation.gamepiece;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.geometry.Translation3d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;

/**
 * Turns a mechanism's exit pose on the robot into a {@link ProjectileStart} on the field. The exit
 * pose's +X axis is the launch direction, as in AdvantageScope component poses: a pitch of -30°
 * aims 30° above the horizon. The piece also carries the robot's velocity, including the sideways
 * speed the exit point has while the robot spins.
 */
public final class LaunchKinematics {
  private static final Translation3d FORWARD = new Translation3d(1.0, 0.0, 0.0);
  private static final double NO_ROLL = 0.0;

  private LaunchKinematics() {}

  /**
   * @param robotPose the robot's true pose on the field
   * @param fieldSpeeds the robot's field-relative velocity
   * @param exitPoseOnRobot where the piece leaves, robot-relative, +X along the launch
   */
  public static ProjectileStart start(
      Pose2d robotPose,
      ChassisSpeeds fieldSpeeds,
      Pose3d exitPoseOnRobot,
      double exitSpeedMetersPerSec) {
    Translation3d direction = FORWARD.rotateBy(exitPoseOnRobot.getRotation());
    double elevationRadians = elevationOf(direction);
    Rotation2d fieldYaw = robotPose.getRotation().plus(yawOnRobotOf(direction));
    Translation2d exitOffset =
        exitPoseOnRobot.getTranslation().toTranslation2d().rotateBy(robotPose.getRotation());
    double groundSpeed = exitSpeedMetersPerSec * Math.cos(elevationRadians);
    Translation2d horizontalVelocity =
        exitPointVelocity(fieldSpeeds, exitOffset).plus(new Translation2d(groundSpeed, fieldYaw));
    return new ProjectileStart(
        robotPose.getTranslation().plus(exitOffset),
        horizontalVelocity,
        exitPoseOnRobot.getZ(),
        exitSpeedMetersPerSec * Math.sin(elevationRadians),
        new Rotation3d(NO_ROLL, -elevationRadians, fieldYaw.getRadians()));
  }

  /** Radians above the horizon. */
  static double elevationOf(Translation3d direction) {
    return Math.atan2(direction.getZ(), Math.hypot(direction.getX(), direction.getY()));
  }

  static Rotation2d yawOnRobotOf(Translation3d direction) {
    return new Rotation2d(direction.getX(), direction.getY());
  }

  /** The robot's velocity plus ω × r at the exit point. */
  private static Translation2d exitPointVelocity(
      ChassisSpeeds fieldSpeeds, Translation2d exitOffset) {
    double omega = fieldSpeeds.omegaRadiansPerSecond;
    return new Translation2d(
        fieldSpeeds.vxMetersPerSecond - omega * exitOffset.getY(),
        fieldSpeeds.vyMetersPerSecond + omega * exitOffset.getX());
  }
}
