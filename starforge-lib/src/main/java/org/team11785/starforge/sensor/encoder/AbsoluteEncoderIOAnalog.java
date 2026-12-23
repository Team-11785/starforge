package org.team11785.starforge.sensor.encoder;

import org.wpilib.hardware.rotation.AnalogEncoder;

/**
 * An analog absolute encoder (MA3 analog, Thrifty, CTRE Mag in analog mode) on a Systemcore analog
 * input. An analog signal cannot show a cut wire (0 V is a real angle), so it always reports
 * connected; prefer a duty-cycle encoder where the choice exists.
 */
public class AbsoluteEncoderIOAnalog implements AbsoluteEncoderIO {
  private static final double ONE_ROTATION_FULL_RANGE = 1.0;
  private static final double NO_EXPECTED_ZERO = 0.0;
  private static final boolean ALWAYS_CONNECTED = true;

  private final AnalogEncoder encoder;
  private final AbsoluteEncoderReading reading;

  public AbsoluteEncoderIOAnalog(AbsoluteEncoderConfig config) {
    encoder = new AnalogEncoder(config.channel(), ONE_ROTATION_FULL_RANGE, NO_EXPECTED_ZERO);
    reading = new AbsoluteEncoderReading(config);
  }

  @Override
  public void updateInputs(AbsoluteEncoderIOInputs inputs) {
    reading.fill(inputs, encoder.get(), ALWAYS_CONNECTED);
  }
}
