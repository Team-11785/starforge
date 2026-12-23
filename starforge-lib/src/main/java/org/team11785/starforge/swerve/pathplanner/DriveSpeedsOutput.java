package org.team11785.starforge.swerve.pathplanner;

import java.util.function.Consumer;
import org.team11785.starforge.swerve.Drive;
import org.wpilib.math.kinematics.ChassisVelocities;

/** Drives the robot at the robot-relative speeds PathPlanner asks for. */
public class DriveSpeedsOutput implements Consumer<ChassisVelocities> {
  private final Drive drive;

  public DriveSpeedsOutput(Drive drive) {
    this.drive = drive;
  }

  @Override
  public void accept(ChassisVelocities speeds) {
    drive.runVelocity(speeds);
  }
}
