package org.team11785.starforge.feedback.led.status;

/** A battery the test sets by hand. */
class FakeBattery implements BatteryMonitor {
  double volts = 12.8;
  boolean brownedOut;

  @Override
  public double voltage() {
    return volts;
  }

  @Override
  public boolean isBrownedOut() {
    return brownedOut;
  }
}
