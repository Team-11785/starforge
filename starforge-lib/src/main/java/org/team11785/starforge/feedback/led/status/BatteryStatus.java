package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.FeedbackSource;

/**
 * Brownout (held for a while, since the roboRIO flag lasts only milliseconds) and low battery. Low
 * battery is judged only while disabled: under load every battery sags below a resting threshold.
 */
public class BatteryStatus implements FeedbackSource {
  public static final double DEFAULT_LOW_RESTING_VOLTS = 12.3;
  public static final double BROWNOUT_HOLD_SECONDS = 2.0;

  private final BatteryMonitor battery;
  private final MatchState match;
  private final FeedbackRequest brownout;
  private final FeedbackRequest lowBattery;
  private final double lowRestingVolts;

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
    lowBattery.setActive(!match.isEnabled() && battery.voltage() < lowRestingVolts);
  }
}
