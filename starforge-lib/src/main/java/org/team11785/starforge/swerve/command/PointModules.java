package org.team11785.starforge.swerve.command;

import org.team11785.starforge.swerve.Drive;
import org.wpilib.command2.Command;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.system.Timer;

/** Steers every module to one angle with the drive motors at zero, for a fixed time. */
public class PointModules extends Command {
  private final Drive drive;
  private final Rotation2d angle;
  private final double holdSeconds;
  private final Timer timer = new Timer();

  public PointModules(Drive drive, Rotation2d angle, double holdSeconds) {
    this.drive = drive;
    this.angle = angle;
    this.holdSeconds = holdSeconds;
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    timer.restart();
  }

  @Override
  public void execute() {
    drive.pointModules(angle);
  }

  @Override
  public boolean isFinished() {
    return timer.hasElapsed(holdSeconds);
  }
}
