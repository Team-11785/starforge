package org.team11785.starforge.sensor.encoder;

/**
 * A duty-cycle encoder is connected only while pulses arrive at its expected rate: WPILib's {@code
 * isConnected()} must agree and the measured frequency must be above the threshold. With the wire
 * cut there are no pulses, the frequency reads 0, and the last angle must not be trusted.
 */
public final class DutyCycleHealth {
  /**
   * Below the slowest supported encoder's PWM rate (CTRE Mag about 244 Hz, US Digital MA3 about 250
   * Hz in 10-bit mode, REV Through Bore about 975 Hz).
   */
  public static final double MINIMUM_FREQUENCY_HZ = 100.0;

  private DutyCycleHealth() {}

  public static boolean connected(boolean wpilibConnected, double frequencyHz) {
    return wpilibConnected && frequencyHz >= MINIMUM_FREQUENCY_HZ;
  }
}
