package org.team11785.starforge.swerve.command;

import org.team11785.starforge.swerve.Drive;
import org.wpilib.command2.Command;

/** Stops, then turns the modules into an X so the robot is hard to push. */
public class StopWithX extends Command {
  private final Drive drive;

  public StopWithX(Drive drive) {
    this.drive = drive;
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    drive.stopWithX();
  }

  @Override
  public boolean isFinished() {
    return drive.isCrossed();
  }
}
