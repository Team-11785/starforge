package org.team11785.starforge.feedback.led.pattern;

/** Where in its cycle a periodic pattern is. */
final class PatternTime {
  private PatternTime() {}

  /** Fraction of the period elapsed, in [0, 1). */
  static double phase(double secondsInState, double periodSeconds) {
    double cycles = secondsInState / periodSeconds;
    return cycles - Math.floor(cycles);
  }
}
