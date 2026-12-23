package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.sensor.AdvantageKitInputsLog;

/**
 * The robot's battery and alert counts as AdvantageKit inputs, under {@code RobotStatus/}. Kept
 * apart from the logged classes so tests can load those without AdvantageKit.
 */
public final class AdvantageKitStatusInputs {
  public static final String BATTERY_KEY = "RobotStatus/Battery";
  public static final String ALERTS_KEY = "RobotStatus/Alerts";

  private AdvantageKitStatusInputs() {}

  /** The Systemcore battery, logged under {@link #BATTERY_KEY}. */
  public static LoggedBatteryMonitor battery() {
    BatteryInputsAutoLogged inputs = new BatteryInputsAutoLogged();
    return new LoggedBatteryMonitor(
        new BatteryIORobotController(), inputs, new AdvantageKitInputsLog(BATTERY_KEY, inputs));
  }

  /** The source's counts, logged under {@link #ALERTS_KEY}. */
  public static LoggedAlertCounts alerts(AlertCounts source) {
    AlertCountInputsAutoLogged inputs = new AlertCountInputsAutoLogged();
    return new LoggedAlertCounts(source, inputs, new AdvantageKitInputsLog(ALERTS_KEY, inputs));
  }
}
