package org.team11785.starforge.aiming.sim;

import edu.wpi.first.math.geometry.Translation3d;
import org.team11785.starforge.aiming.ballistic.LaunchGeometry;
import org.team11785.starforge.simulation.gamepiece.PieceHolder;
import org.team11785.starforge.simulation.gamepiece.PieceLauncher;

/**
 * Fires a held piece in the maple-sim arena the way the real shooter would: along the turret's (or
 * fixed shooter's) yaw, at the hood's angle, at the exit speed the flywheel gives. Pass measured
 * mechanism values, not goals, so a shot taken too early misses in sim too.
 */
public class SimShotLauncher {
  private final PieceLauncher launcher;
  private final PieceHolder holder;
  private final Translation3d exitOnRobot;
  private final LaunchGeometry geometry;

  public SimShotLauncher(
      PieceLauncher launcher,
      PieceHolder holder,
      Translation3d exitOnRobot,
      LaunchGeometry geometry) {
    this.launcher = launcher;
    this.holder = holder;
    this.exitOnRobot = exitOnRobot;
    this.geometry = geometry;
  }

  /**
   * @return whether a piece was launched (false when the holder is empty)
   */
  public boolean fire(
      double yawOnRobotRadians, double launchAngleRadians, double flywheelRadiansPerSecond) {
    return launcher.launchFrom(
        holder,
        ShotExitPose.on(exitOnRobot, yawOnRobotRadians, launchAngleRadians),
        flywheelRadiansPerSecond * geometry.exitSpeedPerFlywheelSpeed());
  }
}
