package org.team11785.starforge.aiming.ready;

import org.wpilib.math.util.MathUtil;

/**
 * The aim is within the target's angular size: atan(r·f / d) for a target of radius r at distance
 * d, where f is the fraction of the radius the shot may use. Far shots need a tighter aim; a floor
 * keeps a point-blank shot from waiting on a tolerance the turret cannot hold.
 */
public class AimOnTarget implements ReadyCheck {
  private final double targetRadiusMeters;
  private final double usableFraction;
  private final double minimumToleranceRadians;

  public AimOnTarget(
      double targetRadiusMeters, double usableFraction, double minimumToleranceRadians) {
    this.targetRadiusMeters = targetRadiusMeters;
    this.usableFraction = usableFraction;
    this.minimumToleranceRadians = minimumToleranceRadians;
  }

  @Override
  public boolean passes(ShotConditions conditions) {
    return Math.abs(aimErrorRadians(conditions)) <= toleranceRadians(conditions.distanceMeters);
  }

  @Override
  public ShotBlocker blocker() {
    return ShotBlocker.AIM;
  }

  public double toleranceRadians(double distanceMeters) {
    double angularHalfSize = Math.atan2(targetRadiusMeters * usableFraction, distanceMeters);
    return Math.max(minimumToleranceRadians, angularHalfSize);
  }

  public static double aimErrorRadians(ShotConditions conditions) {
    return MathUtil.angleModulus(conditions.aimRadians - conditions.aimGoalRadians);
  }
}
