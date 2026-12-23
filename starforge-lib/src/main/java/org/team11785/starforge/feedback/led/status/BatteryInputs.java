package org.team11785.starforge.feedback.led.status;

import org.littletonrobotics.junction.AutoLog;

/** The battery as the Systemcore read it this loop. */
@AutoLog
public class BatteryInputs {
  public double volts = 0.0;
  public boolean brownedOut = false;
}
