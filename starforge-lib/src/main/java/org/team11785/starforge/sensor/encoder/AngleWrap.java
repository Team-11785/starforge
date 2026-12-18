package org.team11785.starforge.sensor.encoder;

/** How a mechanism angle wraps when the sensor rolls over. */
public interface AngleWrap {
  /**
   * @param radians the unwrapped mechanism angle
   * @param periodRadians how far the mechanism turns per sensor rotation
   */
  double wrap(double radians, double periodRadians);
}
