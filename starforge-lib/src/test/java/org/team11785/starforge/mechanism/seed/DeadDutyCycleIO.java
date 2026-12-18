package org.team11785.starforge.mechanism.seed;

import org.team11785.starforge.sensor.encoder.AbsoluteEncoderConfig;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderIO;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderIOInputs;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderReading;
import org.team11785.starforge.sensor.encoder.DutyCycleHealth;

/**
 * A duty-cycle encoder with its signal wire cut: WPILib still says connected for a moment, but no
 * pulses arrive, so the frequency is 0. Runs the same reading path as the real IO.
 */
class DeadDutyCycleIO implements AbsoluteEncoderIO {
  private static final boolean WPILIB_STILL_SAYS_CONNECTED = true;
  private static final int NO_PULSES_HZ = 0;
  private static final double LAST_RAW_ROTATIONS = 0.37;

  private final AbsoluteEncoderReading reading;

  DeadDutyCycleIO(AbsoluteEncoderConfig config) {
    reading = new AbsoluteEncoderReading(config);
  }

  @Override
  public void updateInputs(AbsoluteEncoderIOInputs inputs) {
    reading.fill(
        inputs,
        LAST_RAW_ROTATIONS,
        DutyCycleHealth.connected(WPILIB_STILL_SAYS_CONNECTED, NO_PULSES_HZ));
  }
}
