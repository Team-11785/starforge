package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;
import java.util.List;

/**
 * The closest of several poses (reef faces, loading stations), by straight-line distance. On a tie
 * the first in the list wins.
 */
public class NearestGoal implements AlignGoal {
  private final Pose2d[] candidates;

  /**
   * @param candidates at least one pose
   */
  public NearestGoal(List<Pose2d> candidates) {
    if (candidates.isEmpty()) {
      throw new IllegalArgumentException("NearestGoal needs at least one candidate pose");
    }
    this.candidates = candidates.toArray(new Pose2d[0]);
  }

  @Override
  public Pose2d goal(Pose2d robotPose) {
    Pose2d nearest = candidates[0];
    double nearestDistance = squaredDistance(robotPose, nearest);
    for (Pose2d candidate : candidates) {
      double distance = squaredDistance(robotPose, candidate);
      if (distance < nearestDistance) {
        nearest = candidate;
        nearestDistance = distance;
      }
    }
    return nearest;
  }

  private static double squaredDistance(Pose2d a, Pose2d b) {
    double dx = a.getX() - b.getX();
    double dy = a.getY() - b.getY();
    return dx * dx + dy * dy;
  }
}
