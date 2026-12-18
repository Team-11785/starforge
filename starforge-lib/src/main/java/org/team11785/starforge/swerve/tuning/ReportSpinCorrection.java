package org.team11785.starforge.swerve.tuning;

import edu.wpi.first.wpilibj2.command.Command;
import java.util.function.DoubleSupplier;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.SpinCorrection;
import org.team11785.starforge.tuning.TurnCounter;

/**
 * Holds the robot still and, every loop until cancelled, logs the total turn the heading source
 * reports (coasting included) against the target, and the correction factor from the eye offset.
 */
public class ReportSpinCorrection extends Command {
  private static final String LOG_PREFIX = "Tuning/TenSpin/";

  private final Drive drive;
  private final TurnCounter turnCounter;
  private final double targetDegrees;
  private final DoubleSupplier eyeOffsetDegrees;

  public ReportSpinCorrection(
      Drive drive, TurnCounter turnCounter, double targetDegrees, DoubleSupplier eyeOffsetDegrees) {
    this.drive = drive;
    this.turnCounter = turnCounter;
    this.targetDegrees = targetDegrees;
    this.eyeOffsetDegrees = eyeOffsetDegrees;
    addRequirements(drive);
  }

  @Override
  public void execute() {
    drive.stop();
    turnCounter.update(drive.getRotation().getDegrees());
    double reportedDegrees = Math.abs(turnCounter.totalDegrees());
    double offsetDegrees = eyeOffsetDegrees.getAsDouble();
    Logger.recordOutput(LOG_PREFIX + "TotalHeadingDegrees", reportedDegrees);
    Logger.recordOutput(LOG_PREFIX + "TargetDegrees", targetDegrees);
    Logger.recordOutput(LOG_PREFIX + "HeadingErrorDegrees", reportedDegrees - targetDegrees);
    Logger.recordOutput(LOG_PREFIX + "EyeOffsetDegrees", offsetDegrees);
    Logger.recordOutput(
        LOG_PREFIX + "CorrectionFactor",
        SpinCorrection.correctionFactor(reportedDegrees, targetDegrees, offsetDegrees));
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
