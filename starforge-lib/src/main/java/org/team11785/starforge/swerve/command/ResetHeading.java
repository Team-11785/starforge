package org.team11785.starforge.swerve.command;

import org.team11785.starforge.field.DriverPerspective;
import org.team11785.starforge.swerve.Drive;
import org.wpilib.command2.Command;
import org.wpilib.math.geometry.Pose2d;

/**
 * Re-zero button: point the robot away from the driver, press it, and that direction becomes field
 * forward. Works while disabled too.
 */
public class ResetHeading extends Command {
  private final Drive drive;
  private final DriverPerspective perspective = DriverPerspective.ofDriverStation();

  public ResetHeading(Drive drive) {
    this.drive = drive;
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    drive.setPose(new Pose2d(drive.getPose().getTranslation(), perspective.forwardHeading()));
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
