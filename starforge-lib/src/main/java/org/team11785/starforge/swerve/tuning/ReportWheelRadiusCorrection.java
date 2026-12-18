package org.team11785.starforge.swerve.tuning;

import edu.wpi.first.wpilibj2.command.Command;
import java.util.function.DoubleSupplier;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.DistanceFromStart;
import org.team11785.starforge.tuning.WheelRadiusCorrection;

/**
 * Holds the robot still and, every loop until cancelled, logs the odometry distance, the distance
 * typed in from the tape measure, and the wheel radius that would make them agree.
 */
public class ReportWheelRadiusCorrection extends Command {
  private static final String LOG_PREFIX = "Tuning/WheelRadiusTape/";

  private final Drive drive;
  private final DistanceFromStart distanceFromStart;
  private final DoubleSupplier measuredDistanceMeters;

  public ReportWheelRadiusCorrection(
      Drive drive, DistanceFromStart distanceFromStart, DoubleSupplier measuredDistanceMeters) {
    this.drive = drive;
    this.distanceFromStart = distanceFromStart;
    this.measuredDistanceMeters = measuredDistanceMeters;
    addRequirements(drive);
  }

  @Override
  public void execute() {
    drive.stop();
    double odometryMeters = distanceFromStart.distanceMeters(drive.getPose().getTranslation());
    double measuredMeters = measuredDistanceMeters.getAsDouble();
    double currentRadiusMeters = drive.getWheelRadiusMeters();
    Logger.recordOutput(LOG_PREFIX + "OdometryDistanceMeters", odometryMeters);
    Logger.recordOutput(LOG_PREFIX + "MeasuredDistanceMeters", measuredMeters);
    Logger.recordOutput(LOG_PREFIX + "CurrentWheelRadiusMeters", currentRadiusMeters);
    Logger.recordOutput(
        LOG_PREFIX + "CorrectedWheelRadiusMeters",
        WheelRadiusCorrection.correctedRadiusMeters(
            currentRadiusMeters, odometryMeters, measuredMeters));
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
