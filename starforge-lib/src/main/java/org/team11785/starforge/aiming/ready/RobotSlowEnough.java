package org.team11785.starforge.aiming.ready;

/** The robot's speed is under a limit the shot-on-the-move compensation was checked up to. */
public class RobotSlowEnough implements ReadyCheck {
  private final double maxSpeedMetersPerSec;

  public RobotSlowEnough(double maxSpeedMetersPerSec) {
    this.maxSpeedMetersPerSec = maxSpeedMetersPerSec;
  }

  @Override
  public boolean passes(ShotConditions conditions) {
    return conditions.robotSpeedMetersPerSec <= maxSpeedMetersPerSec;
  }

  @Override
  public ShotBlocker blocker() {
    return ShotBlocker.ROBOT_SPEED;
  }
}
