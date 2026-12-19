package org.team11785.starforge.aiming.sim;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Translation3d;

/**
 * The exit pose {@code LaunchKinematics} expects: robot-relative, +X along the launch. A pitch of
 * minus the launch angle tilts +X above the horizon.
 */
public final class ShotExitPose {
  private static final double NO_ROLL = 0.0;

  private ShotExitPose() {}

  /**
   * @param exitOnRobot where the piece leaves, from the robot's center at the carpet
   * @param yawOnRobotRadians which way the launcher points on the robot
   * @param launchAngleRadians above the horizon
   */
  public static Pose3d on(
      Translation3d exitOnRobot, double yawOnRobotRadians, double launchAngleRadians) {
    return new Pose3d(exitOnRobot, new Rotation3d(NO_ROLL, -launchAngleRadians, yawOnRobotRadians));
  }
}
