package org.team11785.starforge.swerve.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.swerve.Drive;

/** Stops and turns the modules into an X so the robot is hard to push. */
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
    return true;
  }
}
