package org.team11785.starforge.sensor.encoder;

import org.wpilib.hardware.rotation.DutyCycleEncoder;

/**
 * A duty-cycle (PWM) absolute encoder on a Systemcore DIO: REV Through Bore, US Digital MA3, CTRE
 * Mag in PWM mode. WPILib's {@link DutyCycleEncoder} is built with a full range of 1 and no
 * expected zero, so it returns raw rotations in [0, 1); Starforge applies the offset, ratio and
 * inversion.
 */
public class AbsoluteEncoderIODutyCycle implements AbsoluteEncoderIO {
  private static final double ONE_ROTATION_FULL_RANGE = 1.0;
  private static final double NO_EXPECTED_ZERO = 0.0;

  private final DutyCycleEncoder encoder;
  private final AbsoluteEncoderReading reading;

  public AbsoluteEncoderIODutyCycle(AbsoluteEncoderConfig config) {
    encoder = new DutyCycleEncoder(config.channel(), ONE_ROTATION_FULL_RANGE, NO_EXPECTED_ZERO);
    encoder.setConnectedFrequencyThreshold(DutyCycleHealth.MINIMUM_FREQUENCY_HZ);
    reading = new AbsoluteEncoderReading(config);
  }

  @Override
  public void updateInputs(AbsoluteEncoderIOInputs inputs) {
    boolean connected = DutyCycleHealth.connected(encoder.isConnected(), encoder.getFrequency());
    reading.fill(inputs, encoder.get(), connected);
  }
}
