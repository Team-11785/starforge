package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;

/**
 * Snap to lane: the driver keeps control along a line (a wall, a scoring row) while a P loop pulls
 * the robot onto it. The driver's sideways push is replaced, not added.
 */
public class LaneSnap implements TranslationAssist {
  private final double pointX;
  private final double pointY;
  private final double alongX;
  private final double alongY;
  private final double kp;
  private final double maxCorrectionMetersPerSec;

  /**
   * @param lanePoint any point on the lane
   * @param laneDirection the lane's direction on the field
   * @param kp m/s toward the lane per meter off it
   */
  public LaneSnap(
      Translation2d lanePoint,
      Rotation2d laneDirection,
      double kp,
      double maxCorrectionMetersPerSec) {
    pointX = lanePoint.getX();
    pointY = lanePoint.getY();
    alongX = laneDirection.getCos();
    alongY = laneDirection.getSin();
    this.kp = kp;
    this.maxCorrectionMetersPerSec = maxCorrectionMetersPerSec;
  }

  @Override
  public void adjust(Pose2d robotPose, ChassisSpeeds fieldSpeeds) {
    double alongSpeed =
        fieldSpeeds.vxMetersPerSecond * alongX + fieldSpeeds.vyMetersPerSecond * alongY;
    double sidewaysSpeed = correction(offsetFromLane(robotPose));
    fieldSpeeds.vxMetersPerSecond = alongSpeed * alongX - sidewaysSpeed * alongY;
    fieldSpeeds.vyMetersPerSecond = alongSpeed * alongY + sidewaysSpeed * alongX;
  }

  /** Signed distance from the lane, positive to the lane's left. */
  public double offsetFromLane(Pose2d robotPose) {
    double dx = robotPose.getX() - pointX;
    double dy = robotPose.getY() - pointY;
    return alongX * dy - alongY * dx;
  }

  private double correction(double offsetMeters) {
    double speed = -kp * offsetMeters;
    return Math.max(-maxCorrectionMetersPerSec, Math.min(maxCorrectionMetersPerSec, speed));
  }
}
