package org.team11785.starforge.aiming.adapter;

import edu.wpi.first.math.geometry.Pose2d;
import org.team11785.starforge.aiming.ShotMeasurements;
import org.team11785.starforge.mechanism.flywheel.Flywheel;
import org.team11785.starforge.mechanism.pivot.PivotArm;
import org.team11785.starforge.mechanism.turret.Turret;

/** A turret shooter as the ready gate sees it: the turret's field angle is the aim. */
public class TurretShotMeasurements implements ShotMeasurements {
  private final Turret turret;
  private final Flywheel flywheel;
  private final PivotArm hood;

  public TurretShotMeasurements(Turret turret, Flywheel flywheel, PivotArm hood) {
    this.turret = turret;
    this.flywheel = flywheel;
    this.hood = hood;
  }

  @Override
  public double flywheelRadiansPerSecond() {
    return flywheel.velocityRadiansPerSecond();
  }

  @Override
  public double hoodRadians() {
    return hood.angleRadians();
  }

  @Override
  public double aimFieldRadians(Pose2d robot) {
    return turret.fieldAngleRadians(robot.getRotation().getRadians());
  }
}
