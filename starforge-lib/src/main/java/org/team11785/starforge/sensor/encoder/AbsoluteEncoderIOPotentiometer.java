package org.team11785.starforge.sensor.encoder;

import org.wpilib.hardware.rotation.AnalogPotentiometer;

/**
 * A potentiometer on a Systemcore analog input, read as sensor rotations: 0 at 0 V and {@code
 * fullScaleRotations} at full scale (10 for a 10-turn pot). Use {@link NoWrap}; a pot never rolls
 * over. It always reports connected, like any analog sensor.
 */
public class AbsoluteEncoderIOPotentiometer implements AbsoluteEncoderIO {
  private static final double NO_OFFSET = 0.0;
  private static final boolean ALWAYS_CONNECTED = true;

  private final AnalogPotentiometer potentiometer;
  private final AbsoluteEncoderReading reading;

  public AbsoluteEncoderIOPotentiometer(AbsoluteEncoderConfig config, double fullScaleRotations) {
    potentiometer = new AnalogPotentiometer(config.channel(), fullScaleRotations, NO_OFFSET);
    reading = new AbsoluteEncoderReading(config);
  }

  @Override
  public void updateInputs(AbsoluteEncoderIOInputs inputs) {
    reading.fill(inputs, potentiometer.get(), ALWAYS_CONNECTED);
  }
}
