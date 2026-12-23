package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.FeedbackSource;

/**
 * Brownout (held for a while, since the Systemcore flag lasts only milliseconds) and low battery.
 * Low battery is judged only while disabled, since under load every battery sags below a resting
 * threshold, and only after {@link #LOW_CONFIRM_LOOPS} loops in a row below it, so one stale
 * reading (the sim's 12.0 V before the battery model runs) does not flash it.
 */
public class BatteryStatus implements FeedbackSource {
  public static final double DEFAULT_LOW_RESTING_VOLTS = 12.3;
  public static final double BROWNOUT_HOLD_SECONDS = 2.0;
  public static final int LOW_CONFIRM_LOOPS = 10;

  private final BatteryMonitor battery;
  private final MatchState match;
  private final FeedbackRequest brownout;
  private final FeedbackRequest lowBattery;
  private final double lowRestingVolts;
  private int loopsBelowLow = 0;

  public BatteryStatus(
      BatteryMonitor battery,
      MatchState match,
      FeedbackRequest brownout,
      FeedbackRequest lowBattery,
      double lowRestingVolts) {
    this.battery = battery;
    this.match = match;
    this.brownout = brownout;
    this.lowBattery = lowBattery;
    this.lowRestingVolts = lowRestingVolts;
  }

  @Override
  public void update() {
    if (battery.isBrownedOut()) {
      brownout.activateFor(BROWNOUT_HOLD_SECONDS);
    }
    loopsBelowLow = isRestingBelowLow() ? loopsBelowLow + 1 : 0;
    lowBattery.setActive(loopsBelowLow >= LOW_CONFIRM_LOOPS);
  }

  private boolean isRestingBelowLow() {
    return !match.isEnabled() && battery.voltage() < lowRestingVolts;
  }
}
