package org.team11785.starforge.feedback.led.status;

/** The battery as the roboRIO sees it. */
public interface BatteryMonitor {
  double voltage();

  boolean isBrownedOut();
}
