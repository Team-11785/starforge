package org.team11785.starforge.swerve.pathplanner;

import edu.wpi.first.math.kinematics.ChassisSpeeds;
import java.util.function.Supplier;
import org.team11785.starforge.swerve.Drive;

/** Gives PathPlanner the robot's measured robot-relative speeds. */
public class DriveSpeedsSupplier implements Supplier<ChassisSpeeds> {
  private final Drive drive;

  public DriveSpeedsSupplier(Drive drive) {
    this.drive = drive;
  }

  @Override
  public ChassisSpeeds get() {
    return drive.getChassisSpeeds();
  }
}
