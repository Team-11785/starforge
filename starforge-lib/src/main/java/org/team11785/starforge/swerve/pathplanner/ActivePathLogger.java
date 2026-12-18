package org.team11785.starforge.swerve.pathplanner;

import edu.wpi.first.math.geometry.Pose2d;
import java.util.List;
import java.util.function.Consumer;
import org.littletonrobotics.junction.Logger;

/** Logs the path PathPlanner is following, so AdvantageScope can draw it. */
public class ActivePathLogger implements Consumer<List<Pose2d>> {
  private static final String KEY = "Odometry/Trajectory";

  @Override
  public void accept(List<Pose2d> activePath) {
    Logger.recordOutput(KEY, activePath.toArray(new Pose2d[0]));
  }
}
