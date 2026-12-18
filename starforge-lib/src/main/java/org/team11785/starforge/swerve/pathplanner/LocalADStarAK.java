/*
 * Copyright (c) 2021-2026 Littleton Robotics
 * http://github.com/Mechanical-Advantage
 *
 * Use of this source code is governed by a BSD
 * license that can be found in the AdvantageKit-License.md file
 * at the root directory of this project.
 */
package org.team11785.starforge.swerve.pathplanner;

import com.pathplanner.lib.path.GoalEndState;
import com.pathplanner.lib.path.PathConstraints;
import com.pathplanner.lib.path.PathPlannerPath;
import com.pathplanner.lib.pathfinding.Pathfinder;
import edu.wpi.first.math.Pair;
import edu.wpi.first.math.geometry.Translation2d;
import java.util.List;
import org.littletonrobotics.junction.Logger;

/**
 * PathPlanner's AD* pathfinder with its results logged as inputs, so pathfinding replays from the
 * log (from https://gist.github.com/mjansen4857/a8024b55eb427184dbd10ae8923bd57d).
 */
public class LocalADStarAK implements Pathfinder {
  private static final String LOG_KEY = "LocalADStarAK";

  private final ADStarInputs io = new ADStarInputs();

  @Override
  public boolean isNewPathAvailable() {
    if (!Logger.hasReplaySource()) {
      io.updateIsNewPathAvailable();
    }
    Logger.processInputs(LOG_KEY, io);
    return io.isNewPathAvailable;
  }

  @Override
  public PathPlannerPath getCurrentPath(PathConstraints constraints, GoalEndState goalEndState) {
    if (!Logger.hasReplaySource()) {
      io.updateCurrentPathPoints(constraints, goalEndState);
    }
    Logger.processInputs(LOG_KEY, io);
    if (io.currentPathPoints.isEmpty()) {
      return null;
    }
    return PathPlannerPath.fromPathPoints(io.currentPathPoints, constraints, goalEndState);
  }

  @Override
  public void setStartPosition(Translation2d startPosition) {
    if (!Logger.hasReplaySource()) {
      io.adStar.setStartPosition(startPosition);
    }
  }

  @Override
  public void setGoalPosition(Translation2d goalPosition) {
    if (!Logger.hasReplaySource()) {
      io.adStar.setGoalPosition(goalPosition);
    }
  }

  /**
   * @param obs pairs of opposite corners of each obstacle's bounding box
   */
  @Override
  public void setDynamicObstacles(
      List<Pair<Translation2d, Translation2d>> obs, Translation2d currentRobotPos) {
    if (!Logger.hasReplaySource()) {
      io.adStar.setDynamicObstacles(obs, currentRobotPos);
    }
  }
}
