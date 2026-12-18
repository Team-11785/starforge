package org.team11785.starforge.feedback.led.status;

/** A battery IO whose reading the test sets each loop. */
final class ScriptedBatteryIO implements BatteryIO {
  double volts;
  boolean brownedOut;

  ScriptedBatteryIO(double volts) {
    this.volts = volts;
  }

  @Override
  public void updateInputs(BatteryInputs inputs) {
    inputs.volts = volts;
    inputs.brownedOut = brownedOut;
  }
}
