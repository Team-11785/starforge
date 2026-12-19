package org.team11785.starforge.mechanism.turret;

/**
 * Converts between field angles and turret angles. A field-relative aim subtracts the robot's
 * heading, and the turret must turn against the robot's spin to keep pointing the same way, so the
 * robot's angular velocity is subtracted from the wanted field rate.
 */
public class TurretFrame {
  private final double mountYawRadians;

  public TurretFrame(double mountYawRadians) {
    this.mountYawRadians = mountYawRadians;
  }

  public double turretAngleFor(double fieldAngleRadians, double robotHeadingRadians) {
    return fieldAngleRadians - robotHeadingRadians - mountYawRadians;
  }

  public double turretRateFor(double fieldRateRadPerSec, double robotOmegaRadPerSec) {
    return fieldRateRadPerSec - robotOmegaRadPerSec;
  }

  public double fieldAngleOf(double turretAngleRadians, double robotHeadingRadians) {
    return turretAngleRadians + robotHeadingRadians + mountYawRadians;
  }

  /** Which way the turret points on the robot, robot-relative, for a launch exit pose. */
  public double robotYawOf(double turretAngleRadians) {
    return turretAngleRadians + mountYawRadians;
  }
}
