package org.team11785.starforge.feedback.led;

import org.team11785.starforge.feedback.led.pattern.ProgressSource;

/** Progress that climbs a little every step and wraps back to zero. */
class RampProgress implements ProgressSource {
  private static final double STEP = 0.003;

  private double value;

  void step() {
    value = (value + STEP) % 1.0;
  }

  @Override
  public double fraction() {
    return value;
  }
}
