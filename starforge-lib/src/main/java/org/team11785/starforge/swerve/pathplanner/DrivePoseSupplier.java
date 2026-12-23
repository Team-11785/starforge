package org.team11785.starforge.swerve.pathplanner;

import java.util.function.Supplier;
import org.team11785.starforge.swerve.Drive;
import org.wpilib.math.geometry.Pose2d;

/** Gives PathPlanner the robot's odometry pose. */
public class DrivePoseSupplier implements Supplier<Pose2d> {
  private final Drive drive;

  public DrivePoseSupplier(Drive drive) {
    this.drive = drive;
  }

  @Override
  public Pose2d get() {
    return drive.getPose();
  }
}
