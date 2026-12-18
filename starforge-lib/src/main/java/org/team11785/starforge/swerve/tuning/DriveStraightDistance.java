package org.team11785.starforge.swerve.tuning;

import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj2.command.Command;
import java.util.function.DoubleSupplier;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.DistanceFromStart;

/** Drives robot-forward at a steady speed until odometry says it has covered a distance. */
public class DriveStraightDistance extends Command {
  private final Drive drive;
  private final DoubleSupplier speedMetersPerSec;
  private final DoubleSupplier targetDistanceMeters;
  private final DistanceFromStart distanceFromStart;

  /**
   * @param distanceFromStart restarted when this command starts; later commands can keep reading it
   */
  public DriveStraightDistance(
      Drive drive,
      DoubleSupplier speedMetersPerSec,
      DoubleSupplier targetDistanceMeters,
      DistanceFromStart distanceFromStart) {
    this.drive = drive;
    this.speedMetersPerSec = speedMetersPerSec;
    this.targetDistanceMeters = targetDistanceMeters;
    this.distanceFromStart = distanceFromStart;
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    distanceFromStart.start(drive.getPose().getTranslation());
  }

  @Override
  public void execute() {
    drive.runVelocity(new ChassisSpeeds(speedMetersPerSec.getAsDouble(), 0.0, 0.0));
  }

  @Override
  public boolean isFinished() {
    return distanceFromStart.distanceMeters(drive.getPose().getTranslation())
        >= targetDistanceMeters.getAsDouble();
  }

  @Override
  public void end(boolean interrupted) {
    drive.stop();
  }
}
