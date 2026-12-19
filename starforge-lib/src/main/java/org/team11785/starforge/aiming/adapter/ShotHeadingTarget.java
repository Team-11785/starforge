package org.team11785.starforge.aiming.adapter;

import edu.wpi.first.math.geometry.Pose2d;
import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.swerve.align.HeadingTarget;

/**
 * Aims the drive for a robot without a turret: the heading that points the shooter along the shot,
 * and the shot's heading rate as the turn feedforward. Give it to {@code AlignAssistController} in
 * place of {@code AimAtPoint}; the {@code ShotAimer} must update the solution earlier in the loop.
 */
public class ShotHeadingTarget implements HeadingTarget {
  private final MovingShotSolution solution;
  private final double shooterYawOnRobotRadians;

  /**
   * @param shooterYawOnRobotRadians which way the shooter faces on the robot: 0 front, π back
   */
  public ShotHeadingTarget(MovingShotSolution solution, double shooterYawOnRobotRadians) {
    this.solution = solution;
    this.shooterYawOnRobotRadians = shooterYawOnRobotRadians;
  }

  @Override
  public double headingRadians(Pose2d robotPose) {
    return solution.fieldHeadingRadians() - shooterYawOnRobotRadians;
  }

  @Override
  public double headingRateRadPerSec(Pose2d robotPose) {
    return solution.headingRateRadPerSec();
  }
}
