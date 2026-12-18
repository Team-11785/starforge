package org.team11785.starforge.tuning;

/**
 * The scale error of a heading source, found by spinning many turns and checking by eye where the
 * robot really stopped.
 */
public final class SpinCorrection {
  private SpinCorrection() {}

  /**
   * @param reportedDegrees how far the heading source says the robot turned
   * @param targetDegrees the whole number of turns the test asked for
   * @param eyeOffsetDegrees how far past its start mark the robot really stopped, counter-clockwise
   *     positive
   * @return real turn divided by reported turn; multiply the heading scale by this, or 1 before any
   *     turn is reported
   */
  public static double correctionFactor(
      double reportedDegrees, double targetDegrees, double eyeOffsetDegrees) {
    if (reportedDegrees == 0.0) {
      return 1.0;
    }
    return (targetDegrees + eyeOffsetDegrees) / reportedDegrees;
  }
}
