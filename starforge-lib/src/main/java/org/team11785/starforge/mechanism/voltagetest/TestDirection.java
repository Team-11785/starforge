package org.team11785.starforge.mechanism.voltagetest;

import org.team11785.starforge.mechanism.config.SoftLimits;

/** Which way a pass pushes. */
public enum TestDirection {
  FORWARD(1.0),
  REVERSE(-1.0);

  private final double sign;

  TestDirection(double sign) {
    this.sign = sign;
  }

  public double signed(double size) {
    return sign * size;
  }

  /** How far a position is from the end this direction runs into. */
  double roomLeft(SoftLimits travel, double position) {
    double end = this == FORWARD ? travel.maximum() : travel.minimum();
    return sign * (end - position);
  }

  /** The position a pass starts from: just inside the end behind it. */
  double startOf(SoftLimits travel, double endMargin) {
    double behind = this == FORWARD ? travel.minimum() : travel.maximum();
    return behind + sign * endMargin;
  }
}
