package org.team11785.starforge.swerve.pathplanner;

import edu.wpi.first.math.geometry.Pose2d;
import java.util.function.Consumer;
import org.team11785.starforge.swerve.Drive;

/** Lets PathPlanner reset the odometry pose at the start of an auto. */
public class DrivePoseReset implements Consumer<Pose2d> {
  private final Drive drive;

  public DrivePoseReset(Drive drive) {
    this.drive = drive;
  }

  @Override
  public void accept(Pose2d pose) {
    drive.setPose(pose);
  }
}
