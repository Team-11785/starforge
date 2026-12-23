package org.team11785.starforge.mechanism.homing;

import org.team11785.starforge.sensor.limit.LimitSwitch;

/**
 * Homing on a Systemcore limit switch or hall effect: drive slowly toward it with the soft limits
 * ignored until it reads pressed (debounced by the switch), then zero there. Unlike {@link
 * HardStopHoming} the mechanism never pushes against a stop. The switch must be in the robot's
 * {@code SensorRefreshGroup}. A switch wired to the Talon should use {@code HardwareLimits} with
 * auto-set instead, which re-zeroes every time it is hit with no command at all.
 */
public class LimitSwitchHoming implements HomingProcedure {
  private final HomingTarget target;
  private final LimitSwitch limitSwitch;
  private final LimitSwitchHomingSettings settings;
  private boolean found = false;

  public LimitSwitchHoming(
      HomingTarget target, LimitSwitch limitSwitch, LimitSwitchHomingSettings settings) {
    this.target = target;
    this.limitSwitch = limitSwitch;
    this.settings = settings;
  }

  @Override
  public void start() {
    found = false;
    target.runHomingVoltage(settings.volts());
  }

  @Override
  public boolean update() {
    found = limitSwitch.pressed();
    return found;
  }

  @Override
  public void finish() {
    if (found) {
      target.finishHoming(settings.switchPosition());
    } else {
      target.stop();
    }
  }
}
