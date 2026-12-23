package org.team11785.starforge.swerve.odometry;

/** The variance of one estimated quantity: a one-dimensional Kalman filter without its value. */
class ScalarUncertainty {
  private double variance;

  ScalarUncertainty(double standardDeviation) {
    reset(standardDeviation);
  }

  void reset(double standardDeviation) {
    variance = standardDeviation * standardDeviation;
  }

  void grow(double addedVariance) {
    variance += addedVariance;
  }

  void scale(double factor) {
    variance *= factor;
  }

  /** How many standard deviations a measurement's error is, given both uncertainties. */
  double surprise(double error, double measurementStandardDeviation) {
    return Math.abs(error)
        / Math.sqrt(variance + measurementStandardDeviation * measurementStandardDeviation);
  }

  /**
   * Counts the measurement in.
   *
   * @return the Kalman gain: the share of the measurement's error to correct, 0 for an infinite
   *     standard deviation
   */
  double fuse(double measurementStandardDeviation) {
    double gain =
        variance / (variance + measurementStandardDeviation * measurementStandardDeviation);
    variance *= 1.0 - gain;
    return gain;
  }

  double standardDeviation() {
    return Math.sqrt(variance);
  }
}
