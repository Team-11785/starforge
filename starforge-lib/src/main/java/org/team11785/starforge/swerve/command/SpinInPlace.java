package org.team11785.starforge.swerve.command;

import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.swerve.Drive;

/** Turns in place counter-clockwise, ramping up to a fixed rate, until cancelled. */
public class SpinInPlace extends Command {
  private final Drive drive;
  private final double rateRadPerSec;
  private final SlewRateLimiter rampLimiter;

  public SpinInPlace(Drive drive, double rateRadPerSec, double rampRadPerSecSquared) {
    this.drive = drive;
    this.rateRadPerSec = rateRadPerSec;
    this.rampLimiter = new SlewRateLimiter(rampRadPerSecSquared);
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    rampLimiter.reset(0.0);
  }

  @Override
  public void execute() {
    drive.runVelocity(new ChassisSpeeds(0.0, 0.0, rampLimiter.calculate(rateRadPerSec)));
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
