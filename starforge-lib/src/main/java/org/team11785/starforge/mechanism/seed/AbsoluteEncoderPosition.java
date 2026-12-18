package org.team11785.starforge.mechanism.seed;

import org.team11785.starforge.sensor.encoder.AbsoluteEncoder;

/** A pivot's angle from an absolute encoder on its shaft (or geared to under one turn). */
public class AbsoluteEncoderPosition implements ExternalPositionSource {
  private final AbsoluteEncoder encoder;

  public AbsoluteEncoderPosition(AbsoluteEncoder encoder) {
    this.encoder = encoder;
  }

  @Override
  public boolean available() {
    return encoder.connected();
  }

  @Override
  public double position() {
    return encoder.angleRadians();
  }
}
