package org.team11785.starforge.feedback.led.io;

import org.team11785.starforge.feedback.led.pattern.ProgressSource;

/** Progress the test sets by hand. */
class StepProgress implements ProgressSource {
  double value;

  @Override
  public double fraction() {
    return value;
  }
}
