package org.team11785.starforge.swerve.path.command;

import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.align.AlignGains;
import org.team11785.starforge.swerve.align.AlignTolerance;
import org.team11785.starforge.swerve.path.DrivePath;
import org.team11785.starforge.swerve.path.PathFollower;
import org.team11785.starforge.swerve.path.PathSource;
import org.wpilib.command2.Command;
import org.wpilib.framework.TimedRobot;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * Drives a curved path and stops at its end. Follow it with a {@code DriveToPose} when the last
 * centimeters matter.
 */
public class FollowPath extends Command {
  private final Drive drive;
  private final PathSource source;
  private final PathFollower follower;

  public FollowPath(Drive drive, PathSource source, PathFollower follower) {
    this.drive = drive;
    this.source = source;
    this.follower = follower;
    addRequirements(drive);
  }

  /** With the gains and tolerance {@code DriveToPose} uses. */
  public FollowPath(Drive drive, PathSource source) {
    this(drive, source, new PathFollower(AlignGains.defaults(), AlignTolerance.defaults()));
  }

  @Override
  public void initialize() {
    DrivePath path = source.path();
    follower.start(path);
    PathLog.writeStart(path);
  }

  @Override
  public void execute() {
    Pose2d pose = drive.getPose();
    ChassisVelocities fieldVelocity = follower.calculate(pose, TimedRobot.DEFAULT_PERIOD);
    drive.runVelocity(fieldVelocity.toRobotRelative(pose.getRotation()));
    PathLog.write(follower);
  }

  @Override
  public boolean isFinished() {
    return follower.isFinished();
  }

  @Override
  public void end(boolean interrupted) {
    drive.stop();
  }
}
