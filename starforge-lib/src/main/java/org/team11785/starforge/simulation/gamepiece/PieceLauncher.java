package org.team11785.starforge.simulation.gamepiece;

import org.ironmaple.simulation.SimulatedArena;
import org.ironmaple.simulation.drivesims.AbstractDriveTrainSimulation;
import org.wpilib.math.geometry.Pose3d;

/**
 * Ejects a held piece as a maple-sim projectile from a mechanism's exit pose, at an exit speed. The
 * arena then flies it and decides whether it scores.
 */
public class PieceLauncher {
  private final AbstractDriveTrainSimulation drivetrain;
  private final SimulatedArena arena;
  private final ProjectileFactory projectiles;

  public PieceLauncher(
      AbstractDriveTrainSimulation drivetrain,
      SimulatedArena arena,
      ProjectileFactory projectiles) {
    this.drivetrain = drivetrain;
    this.arena = arena;
    this.projectiles = projectiles;
  }

  /**
   * Takes one piece from the holder and launches it; does nothing when the holder is empty.
   *
   * @param exitPoseOnRobot robot-relative, +X along the launch (see {@link LaunchKinematics})
   * @return whether a piece was launched
   */
  public boolean launchFrom(
      PieceHolder holder, Pose3d exitPoseOnRobot, double exitSpeedMetersPerSec) {
    if (!holder.remove()) {
      return false;
    }
    launch(exitPoseOnRobot, exitSpeedMetersPerSec);
    return true;
  }

  public void launch(Pose3d exitPoseOnRobot, double exitSpeedMetersPerSec) {
    ProjectileStart start =
        LaunchKinematics.start(
            drivetrain.getSimulatedDriveTrainPose(),
            drivetrain.getDriveTrainSimulatedChassisVelocitiesFieldRelative(),
            exitPoseOnRobot,
            exitSpeedMetersPerSec);
    arena.addGamePieceProjectile(projectiles.create(start));
  }
}
