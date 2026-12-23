package org.team11785.starforge.sensor.encoder;

import org.wpilib.hardware.discrete.CounterBase.EncodingType;
import org.wpilib.hardware.rotation.QuadratureEncoder;

/**
 * A quadrature encoder on two Systemcore I/O pins (WPILib {@link QuadratureEncoder}), decoded 4x.
 */
public class RelativeEncoderIOQuadrature implements RelativeEncoderIO {
  private final QuadratureEncoder encoder;
  private double positionAtReset = 0.0;

  public RelativeEncoderIOQuadrature(QuadratureEncoderConfig config) {
    encoder =
        new QuadratureEncoder(
            config.channelA(), config.channelB(), config.inverted(), EncodingType.X4);
    encoder.setDistancePerPulse(config.distancePerPulse());
  }

  @Override
  public void updateInputs(RelativeEncoderIOInputs inputs) {
    inputs.position = encoder.getDistance() + positionAtReset;
    inputs.velocity = encoder.getRate();
  }

  @Override
  public void resetPosition(double position) {
    encoder.reset();
    positionAtReset = position;
  }
}
