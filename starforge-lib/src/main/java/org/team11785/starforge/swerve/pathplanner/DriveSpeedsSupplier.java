package org.team11785.starforge.swerve.pathplanner;

import java.util.function.Supplier;
import org.team11785.starforge.swerve.Drive;
import org.wpilib.math.kinematics.ChassisVelocities;

/** Gives PathPlanner the robot's measured robot-relative speeds. */
public class DriveSpeedsSupplier implements Supplier<ChassisVelocities> {
  private final Drive drive;

  public DriveSpeedsSupplier(Drive drive) {
    this.drive = drive;
  }

  @Override
  public ChassisVelocities get() {
    return drive.getChassisSpeeds();
  }
}
