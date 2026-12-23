package org.team11785.starforge.mechanism.seed;

import org.team11785.starforge.sensor.limit.LimitSwitch;

/**
 * A Systemcore limit switch as a position reference: while it is pressed the mechanism is at the
 * switch. For a switch wired to the Talon, use {@code HardwareLimits} with auto-set instead.
 */
public class LimitSwitchPosition implements ExternalPositionSource {
  private final LimitSwitch limitSwitch;
  private final double switchPosition;

  public LimitSwitchPosition(LimitSwitch limitSwitch, double switchPosition) {
    this.limitSwitch = limitSwitch;
    this.switchPosition = switchPosition;
  }

  @Override
  public boolean available() {
    return limitSwitch.pressed();
  }

  @Override
  public double position() {
    return switchPosition;
  }
}
