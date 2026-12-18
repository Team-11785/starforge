package org.team11785.starforge.sensor.encoder;

/** No wrap: a potentiometer, whose full scale never rolls over. */
public class NoWrap implements AngleWrap {
  @Override
  public double wrap(double radians, double periodRadians) {
    return radians;
  }
}
