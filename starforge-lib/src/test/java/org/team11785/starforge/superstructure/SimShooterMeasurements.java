package org.team11785.starforge.superstructure;

import edu.wpi.first.math.geometry.Pose2d;
import org.team11785.starforge.aiming.ShotMeasurements;

/** The example shooter's joints as the ready gate reads them. */
final class SimShooterMeasurements implements ShotMeasurements {
  private final SimTurretShotJoint turret;
  private final SimHoodShotJoint hood;
  private final SimFlywheelShotJoint flywheel;

  SimShooterMeasurements(
      SimTurretShotJoint turret, SimHoodShotJoint hood, SimFlywheelShotJoint flywheel) {
    this.turret = turret;
    this.hood = hood;
    this.flywheel = flywheel;
  }

  @Override
  public double flywheelRadiansPerSecond() {
    return flywheel.position();
  }

  @Override
  public double hoodRadians() {
    return hood.position();
  }

  @Override
  public double aimFieldRadians(Pose2d robot) {
    return turret.fieldAngleRadians(robot.getRotation().getRadians());
  }
}
