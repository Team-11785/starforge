package org.team11785.starforge.aiming.adapter;

import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.mechanism.turret.Turret;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** Points a turret along the shot, field-relative, with the heading rate as feedforward. */
public class TurretShotAim {
  private final Turret turret;

  public TurretShotAim(Turret turret) {
    this.turret = turret;
  }

  public void aim(MovingShotSolution solution, Pose2d robot, ChassisVelocities fieldSpeeds) {
    turret.aimFieldRelative(
        solution.fieldHeadingRadians(),
        solution.headingRateRadPerSec(),
        robot.getRotation().getRadians(),
        fieldSpeeds.omega);
  }
}
