package org.team11785.starforge.swerve.tuning;

import java.util.function.DoubleSupplier;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.TurnCounter;
import org.wpilib.command2.Command;
import org.wpilib.math.filter.SlewRateLimiter;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.math.util.UnitConversions;

/** Spins in place, ramping up to a rate, until the heading has turned a target amount. */
public class SpinUntilTurned extends Command {
  private static final double RAMP_DEGREES_PER_SEC_SQUARED = 180.0;

  private final Drive drive;
  private final DoubleSupplier rateDegreesPerSec;
  private final double targetDegrees;
  private final TurnCounter turnCounter;
  private final SlewRateLimiter rampLimiter = new SlewRateLimiter(RAMP_DEGREES_PER_SEC_SQUARED);

  /**
   * @param turnCounter reset when this command starts; later commands can keep updating it
   */
  public SpinUntilTurned(
      Drive drive,
      DoubleSupplier rateDegreesPerSec,
      double targetDegrees,
      TurnCounter turnCounter) {
    this.drive = drive;
    this.rateDegreesPerSec = rateDegreesPerSec;
    this.targetDegrees = targetDegrees;
    this.turnCounter = turnCounter;
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    turnCounter.reset(drive.getRawHeading().getDegrees());
    rampLimiter.reset(0.0);
  }

  @Override
  public void execute() {
    turnCounter.update(drive.getRawHeading().getDegrees());
    double degreesPerSec = rampLimiter.calculate(rateDegreesPerSec.getAsDouble());
    drive.runVelocity(
        new ChassisVelocities(0.0, 0.0, UnitConversions.degreesToRadians(degreesPerSec)));
  }

  @Override
  public boolean isFinished() {
    return Math.abs(turnCounter.totalDegrees()) >= targetDegrees;
  }

  @Override
  public void end(boolean interrupted) {
    drive.stop();
  }
}
