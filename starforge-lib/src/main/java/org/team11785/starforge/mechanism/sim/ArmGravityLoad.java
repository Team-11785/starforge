package org.team11785.starforge.mechanism.sim;

/**
 * Gravity on an arm measured against world horizontal: the arm's angle is added to its mount's
 * angle, and the mount's acceleration acts on the center of mass like extra gravity.
 */
public class ArmGravityLoad implements PlantLoad {
  private final double massKg;
  private final double centerOfMassRadiusMeters;
  private final MountMotion mount;

  public ArmGravityLoad(double massKg, double centerOfMassRadiusMeters, MountMotion mount) {
    this.massKg = massKg;
    this.centerOfMassRadiusMeters = centerOfMassRadiusMeters;
    this.mount = mount;
  }

  @Override
  public double opposingEffort(double angleRadians) {
    double worldAngle = angleRadians + mount.frameAngleRadians();
    double downward =
        SimGravity.METERS_PER_SECOND_SQUARED + mount.verticalAccelerationMetersPerSecondSquared();
    double backward = mount.horizontalAccelerationMetersPerSecondSquared();
    return massKg
        * centerOfMassRadiusMeters
        * (downward * Math.cos(worldAngle) - backward * Math.sin(worldAngle));
  }
}
