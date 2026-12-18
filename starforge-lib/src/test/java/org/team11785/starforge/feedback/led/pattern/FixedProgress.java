package org.team11785.starforge.feedback.led.pattern;

/** Progress the test sets by hand. */
class FixedProgress implements ProgressSource {
  double value;

  @Override
  public double fraction() {
    return value;
  }
}
