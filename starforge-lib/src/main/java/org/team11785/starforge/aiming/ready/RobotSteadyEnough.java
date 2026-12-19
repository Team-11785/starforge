package org.team11785.starforge.aiming.ready;

/**
 * The robot's acceleration is under a limit: the compensation assumes the velocity at release
 * holds, and hard acceleration also shakes the piece in the launcher.
 */
public class RobotSteadyEnough implements ReadyCheck {
  private final double maxAccelerationMetersPerSecSquared;

  public RobotSteadyEnough(double maxAccelerationMetersPerSecSquared) {
    this.maxAccelerationMetersPerSecSquared = maxAccelerationMetersPerSecSquared;
  }

  @Override
  public boolean passes(ShotConditions conditions) {
    return conditions.robotAccelerationMetersPerSecSquared <= maxAccelerationMetersPerSecSquared;
  }

  @Override
  public ShotBlocker blocker() {
    return ShotBlocker.ROBOT_ACCELERATION;
  }
}
