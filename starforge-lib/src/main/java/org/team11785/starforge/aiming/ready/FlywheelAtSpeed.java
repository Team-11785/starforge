package org.team11785.starforge.aiming.ready;

/** The flywheel is within a tolerance of the shot's speed. */
public class FlywheelAtSpeed implements ReadyCheck {
  private final double toleranceRadiansPerSecond;

  public FlywheelAtSpeed(double toleranceRadiansPerSecond) {
    this.toleranceRadiansPerSecond = toleranceRadiansPerSecond;
  }

  @Override
  public boolean passes(ShotConditions conditions) {
    return Math.abs(conditions.flywheelRadiansPerSecond - conditions.flywheelGoalRadiansPerSecond)
        <= toleranceRadiansPerSecond;
  }

  @Override
  public ShotBlocker blocker() {
    return ShotBlocker.FLYWHEEL;
  }
}
