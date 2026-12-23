package org.team11785.starforge.swerve.odometry;

import org.wpilib.math.geometry.Pose2d;

/**
 * What vision has taught the robot so far: the odometry pose {@code odometryAnchor} was really
 * {@code fieldAnchor}. It moves any odometry pose, past or present, onto the field, so frames from
 * cameras with different latencies can arrive in any order without undoing each other.
 */
record PoseCorrection(Pose2d fieldAnchor, Pose2d odometryAnchor) {
  static final PoseCorrection NONE = new PoseCorrection(Pose2d.ZERO, Pose2d.ZERO);

  Pose2d apply(Pose2d odometryPose) {
    return fieldAnchor.plus(odometryPose.minus(odometryAnchor));
  }
}
