package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.LimitSwitchSource;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.sensor.limit.SimSwitchPlacement;
import org.team11785.starforge.sensor.limit.SimSwitchTrigger;
import org.team11785.starforge.sensor.limit.SwitchSide;

/**
 * A simulated Talon FX's hardware limit switches: each closes when the plant's true position
 * reaches it, the output toward a closed switch is cut, and a switch with auto-set sets the encoder
 * to its value each time it closes. The real Talon does the same in its own loop.
 */
public class SimHardLimits {
  private static final double NO_AUTOSET = Double.NaN;

  private final LimitSwitchSource forward;
  private final LimitSwitchSource reverse;
  private final SimSwitchTrigger forwardTrigger;
  private final SimSwitchTrigger reverseTrigger;
  private double pendingAutoset = NO_AUTOSET;

  public SimHardLimits(HardwareLimits limits, SoftLimits travel, SimLimitSwitchOptions placement) {
    forward = limits.forward();
    reverse = limits.reverse();
    forwardTrigger =
        new SimSwitchTrigger(
            new SimSwitchPlacement(
                switchPosition(forward, travel.maximum()) + placement.forwardTriggerOffset(),
                placement.hysteresis(),
                SwitchSide.ABOVE));
    reverseTrigger =
        new SimSwitchTrigger(
            new SimSwitchPlacement(
                switchPosition(reverse, travel.minimum()) + placement.reverseTriggerOffset(),
                placement.hysteresis(),
                SwitchSide.BELOW));
  }

  public static SimHardLimits none() {
    return new SimHardLimits(
        HardwareLimits.NONE, SoftLimits.UNLIMITED, SimLimitSwitchOptions.AT_CONFIGURED_POSITIONS);
  }

  /** Moves the switches to the plant's true position; a switch that just closed may auto-set. */
  public void update(double truePosition) {
    boolean forwardWasAsserted = forwardAsserted();
    boolean reverseWasAsserted = reverseAsserted();
    forwardTrigger.update(truePosition);
    reverseTrigger.update(truePosition);
    queueAutoset(forward, !forwardWasAsserted && forwardAsserted());
    queueAutoset(reverse, !reverseWasAsserted && reverseAsserted());
  }

  /** Zero when the volts push toward a closed switch. */
  public double limitVolts(double volts) {
    boolean intoForward = volts > 0.0 && forwardAsserted();
    boolean intoReverse = volts < 0.0 && reverseAsserted();
    return intoForward || intoReverse ? 0.0 : volts;
  }

  public boolean forwardAsserted() {
    return forward.enabled() && forwardTrigger.pressed();
  }

  public boolean reverseAsserted() {
    return reverse.enabled() && reverseTrigger.pressed();
  }

  public boolean autosetPending() {
    return !Double.isNaN(pendingAutoset);
  }

  /** The auto-set position waiting to be applied; clears it. */
  public double takeAutoset() {
    double value = pendingAutoset;
    pendingAutoset = NO_AUTOSET;
    return value;
  }

  private void queueAutoset(LimitSwitchSource source, boolean justClosed) {
    if (justClosed && source.autosetPosition()) {
      pendingAutoset = source.autosetValue();
    }
  }

  private static double switchPosition(LimitSwitchSource source, double endOfTravel) {
    return source.autosetPosition() ? source.autosetValue() : endOfTravel;
  }
}
