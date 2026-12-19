package org.team11785.starforge.hardware.rev;

/** The encoder a Spark mechanism reports and closes its loop on, in mechanism units. */
public interface SparkFeedbackReader {
  double position();

  double velocity();

  /**
   * Makes the encoder read {@code position} now.
   *
   * @return whether it took; an absolute encoder never moves its zero and returns true
   */
  boolean resetPosition(double position);
}
