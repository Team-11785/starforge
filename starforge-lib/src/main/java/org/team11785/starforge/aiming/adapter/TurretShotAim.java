package org.team11785.starforge.aiming.adapter;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.mechanism.turret.Turret;

/** Points a turret along the shot, field-relative, with the heading rate as feedforward. */
public class TurretShotAim {
  private final Turret turret;

  public TurretShotAim(Turret turret) {
    this.turret = turret;
  }

  public void aim(MovingShotSolution solution, Pose2d robot, ChassisSpeeds fieldSpeeds) {
    turret.aimFieldRelative(
        solution.fieldHeadingRadians(),
        solution.headingRateRadPerSec(),
        robot.getRotation().getRadians(),
        fieldSpeeds.omegaRadiansPerSecond);
  }
}
