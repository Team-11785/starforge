package org.team11785.starforge.swerve.command;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.swerve.Drive;

/**
 * Tells odometry where the robot is, as an auto does at its first step. Runs once and works while
 * disabled, so a pre-match reset can be bound to a button.
 */
public class ResetOdometry extends Command {
  private final Drive drive;
  private final Pose2d pose;

  public ResetOdometry(Drive drive, Pose2d pose) {
    this.drive = drive;
    this.pose = pose;
  }

  @Override
  public void initialize() {
    drive.setPose(pose);
  }

  @Override
  public boolean isFinished() {
    return true;
  }

  @Override
  public boolean runsWhenDisabled() {
    return true;
  }
}
