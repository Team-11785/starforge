package org.team11785.starforge.swerve.pathplanner;

import edu.wpi.first.math.kinematics.ChassisSpeeds;
import java.util.function.Consumer;
import org.team11785.starforge.swerve.Drive;

/** Drives the robot at the robot-relative speeds PathPlanner asks for. */
public class DriveSpeedsOutput implements Consumer<ChassisSpeeds> {
  private final Drive drive;

  public DriveSpeedsOutput(Drive drive) {
    this.drive = drive;
  }

  @Override
  public void accept(ChassisSpeeds speeds) {
    drive.runVelocity(speeds);
  }
}
