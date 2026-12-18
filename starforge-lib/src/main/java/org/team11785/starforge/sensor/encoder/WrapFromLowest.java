package org.team11785.starforge.sensor.encoder;

/**
 * Angles wrap into [lowest, lowest + period). Put {@code lowest} in the part of the circle the
 * mechanism never reaches, so its travel never crosses the seam: an arm that travels -90° to +100°
 * wraps from about -135°.
 */
public class WrapFromLowest implements AngleWrap {
  private final double lowestRadians;

  public WrapFromLowest(double lowestRadians) {
    this.lowestRadians = lowestRadians;
  }

  @Override
  public double wrap(double radians, double periodRadians) {
    return lowestRadians + floorModulo(radians - lowestRadians, periodRadians);
  }

  private static double floorModulo(double value, double period) {
    return value - period * Math.floor(value / period);
  }
}
