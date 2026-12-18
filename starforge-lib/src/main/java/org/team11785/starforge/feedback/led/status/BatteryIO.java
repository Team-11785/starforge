package org.team11785.starforge.feedback.led.status;

/** Reads the battery into {@link BatteryInputs}; never called in replay. */
public interface BatteryIO {
  void updateInputs(BatteryInputs inputs);
}
