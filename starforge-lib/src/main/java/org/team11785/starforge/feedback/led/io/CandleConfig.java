package org.team11785.starforge.feedback.led.io;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.signals.StripTypeValue;

/**
 * A CTRE CANdle. {@code firstStripLed} is the CANdle index of strip LED 0: 8 when the strip hangs
 * off the CANdle (indices 0-7 are its onboard LEDs), 0 to include the onboard LEDs in the strip.
 */
public record CandleConfig(
    int canId,
    CANBus canBus,
    StripTypeValue stripType,
    double brightnessScalar,
    int firstStripLed) {
  public static final int ONBOARD_LED_COUNT = 8;
}
