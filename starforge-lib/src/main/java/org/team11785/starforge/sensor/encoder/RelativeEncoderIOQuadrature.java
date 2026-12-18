package org.team11785.starforge.sensor.encoder;

import edu.wpi.first.wpilibj.CounterBase.EncodingType;
import edu.wpi.first.wpilibj.Encoder;

/** A quadrature encoder on two roboRIO DIOs (WPILib {@link Encoder}), decoded 4x. */
public class RelativeEncoderIOQuadrature implements RelativeEncoderIO {
  private final Encoder encoder;
  private double positionAtReset = 0.0;

  public RelativeEncoderIOQuadrature(QuadratureEncoderConfig config) {
    encoder =
        new Encoder(config.channelA(), config.channelB(), config.inverted(), EncodingType.k4X);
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
