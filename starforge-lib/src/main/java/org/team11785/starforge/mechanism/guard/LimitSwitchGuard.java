package org.team11785.starforge.mechanism.guard;

import org.team11785.starforge.sensor.limit.LimitSwitch;

/**
 * Blocks output toward a pressed Systemcore limit switch. It sees the switch once per loop, about
 * 20 ms later than a Talon hardware limit would; give it a switch that is not wired to the Talon.
 * For a mechanism with only one switch, pass a {@code LimitSwitch} over {@code LimitSwitchIONone}
 * for the other end.
 */
public class LimitSwitchGuard implements OutputGuard {
  private final LimitSwitch forward;
  private final LimitSwitch reverse;

  public LimitSwitchGuard(LimitSwitch forward, LimitSwitch reverse) {
    this.forward = forward;
    this.reverse = reverse;
  }

  @Override
  public boolean blocks(double direction) {
    return (direction > 0.0 && forward.pressed()) || (direction < 0.0 && reverse.pressed());
  }
}
