package org.team11785.starforge.aiming.ready;

/** The hood (or shooter pivot) is within a tolerance of the shot's angle. */
public class HoodAtAngle implements ReadyCheck {
  private final double toleranceRadians;

  public HoodAtAngle(double toleranceRadians) {
    this.toleranceRadians = toleranceRadians;
  }

  @Override
  public boolean passes(ShotConditions conditions) {
    return Math.abs(conditions.hoodRadians - conditions.hoodGoalRadians) <= toleranceRadians;
  }

  @Override
  public ShotBlocker blocker() {
    return ShotBlocker.HOOD;
  }
}
