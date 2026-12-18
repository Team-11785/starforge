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
import com.pathplanner.lib.path.PathPoint;
import com.pathplanner.lib.pathfinding.LocalADStar;
import edu.wpi.first.math.geometry.Translation2d;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.littletonrobotics.junction.LogTable;
import org.littletonrobotics.junction.inputs.LoggableInputs;

/** The AD* pathfinder's results as logged inputs: whether a path is new, and its points as x, y. */
class ADStarInputs implements LoggableInputs {
  private static final String NEW_PATH_KEY = "IsNewPathAvailable";
  private static final String POINTS_KEY = "CurrentPathPoints";
  private static final int VALUES_PER_POINT = 2;

  final LocalADStar adStar = new LocalADStar();
  boolean isNewPathAvailable = false;
  List<PathPoint> currentPathPoints = Collections.emptyList();

  @Override
  public void toLog(LogTable table) {
    table.put(NEW_PATH_KEY, isNewPathAvailable);
    table.put(POINTS_KEY, flattenedPoints());
  }

  @Override
  public void fromLog(LogTable table) {
    isNewPathAvailable = table.get(NEW_PATH_KEY, false);
    currentPathPoints = pointsFrom(table.get(POINTS_KEY, new double[0]));
  }

  void updateIsNewPathAvailable() {
    isNewPathAvailable = adStar.isNewPathAvailable();
  }

  void updateCurrentPathPoints(PathConstraints constraints, GoalEndState goalEndState) {
    PathPlannerPath currentPath = adStar.getCurrentPath(constraints, goalEndState);
    if (currentPath != null) {
      currentPathPoints = currentPath.getAllPathPoints();
    } else {
      currentPathPoints = Collections.emptyList();
    }
  }

  private double[] flattenedPoints() {
    double[] pointsLogged = new double[currentPathPoints.size() * VALUES_PER_POINT];
    int index = 0;
    for (PathPoint point : currentPathPoints) {
      pointsLogged[index] = point.position.getX();
      pointsLogged[index + 1] = point.position.getY();
      index += VALUES_PER_POINT;
    }
    return pointsLogged;
  }

  private static List<PathPoint> pointsFrom(double[] pointsLogged) {
    List<PathPoint> pathPoints = new ArrayList<>();
    for (int i = 0; i < pointsLogged.length; i += VALUES_PER_POINT) {
      pathPoints.add(new PathPoint(new Translation2d(pointsLogged[i], pointsLogged[i + 1]), null));
    }
    return pathPoints;
  }
}
