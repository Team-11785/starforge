package org.team11785.starforge.mechanism.seed;

import org.team11785.starforge.sensor.encoder.AbsoluteEncoder;

/**
 * An elevator's height from an absolute encoder that turns less than once over the whole travel
 * (geared down from the drum): height = metersAtZeroAngle + metersPerRadian × angle.
 */
public class LinearAbsolutePosition implements ExternalPositionSource {
  private final AbsoluteEncoder encoder;
  private final double metersAtZeroAngle;
  private final double metersPerRadian;

  public LinearAbsolutePosition(
      AbsoluteEncoder encoder, double metersAtZeroAngle, double metersPerRadian) {
    this.encoder = encoder;
    this.metersAtZeroAngle = metersAtZeroAngle;
    this.metersPerRadian = metersPerRadian;
  }

  @Override
  public boolean available() {
    return encoder.connected();
  }

  @Override
  public double position() {
    return metersAtZeroAngle + metersPerRadian * encoder.angleRadians();
  }
}
