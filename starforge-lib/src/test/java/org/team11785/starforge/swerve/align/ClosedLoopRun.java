package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;

/** What one closed-loop drive-to-pose run did. */
class ClosedLoopRun {
  double seconds = 0.0;
  double overshootMeters = 0.0;
  boolean atGoal = false;
  Pose2d finalPose = Pose2d.kZero;
}
