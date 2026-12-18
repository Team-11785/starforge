package org.team11785.starforge.swerve.pathplanner;

import edu.wpi.first.math.geometry.Pose2d;
import java.util.function.Consumer;
import org.littletonrobotics.junction.Logger;

/** Logs where PathPlanner wants the robot to be right now. */
public class TargetPoseLogger implements Consumer<Pose2d> {
  private static final String KEY = "Odometry/TrajectorySetpoint";

  @Override
  public void accept(Pose2d targetPose) {
    Logger.recordOutput(KEY, targetPose);
  }
}
