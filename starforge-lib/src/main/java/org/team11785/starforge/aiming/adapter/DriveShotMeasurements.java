package org.team11785.starforge.aiming.adapter;

import edu.wpi.first.math.geometry.Pose2d;
import org.team11785.starforge.aiming.ShotMeasurements;
import org.team11785.starforge.mechanism.flywheel.Flywheel;
import org.team11785.starforge.mechanism.pivot.PivotArm;

/** A fixed shooter aimed by turning the drive: the robot's heading is the aim. */
public class DriveShotMeasurements implements ShotMeasurements {
  private final Flywheel flywheel;
  private final PivotArm hood;
  private final double shooterYawOnRobotRadians;

  public DriveShotMeasurements(Flywheel flywheel, PivotArm hood, double shooterYawOnRobotRadians) {
    this.flywheel = flywheel;
    this.hood = hood;
    this.shooterYawOnRobotRadians = shooterYawOnRobotRadians;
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
    return robot.getRotation().getRadians() + shooterYawOnRobotRadians;
  }
}
