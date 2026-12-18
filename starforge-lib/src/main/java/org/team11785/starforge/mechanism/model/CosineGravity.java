package org.team11785.starforge.mechanism.model;

/** Arms: full load at horizontal (0 rad), none straight up or down. */
public class CosineGravity implements GravityLoad {
  @Override
  public double kGScale(double positionRadians) {
    return Math.cos(positionRadians);
  }
}
