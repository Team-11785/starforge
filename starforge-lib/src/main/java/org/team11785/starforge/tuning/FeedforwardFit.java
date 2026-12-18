package org.team11785.starforge.tuning;

import java.util.List;

/**
 * Fits voltage = kS + kV * velocity through ramp samples with least squares. Pass velocities in
 * rad/s (or m/s for linear motion) so kV comes out in Starforge's units, volts per rad/s.
 */
public final class FeedforwardFit {
  private FeedforwardFit() {}

  public static FeedforwardGains fit(List<Double> velocities, List<Double> voltages) {
    int n = velocities.size();
    double sumX = 0.0;
    double sumY = 0.0;
    double sumXY = 0.0;
    double sumX2 = 0.0;
    for (int i = 0; i < n; i++) {
      sumX += velocities.get(i);
      sumY += voltages.get(i);
      sumXY += velocities.get(i) * voltages.get(i);
      sumX2 += velocities.get(i) * velocities.get(i);
    }
    double denominator = n * sumX2 - sumX * sumX;
    double kS = (sumY * sumX2 - sumX * sumXY) / denominator;
    double kV = (n * sumXY - sumX * sumY) / denominator;
    return new FeedforwardGains(kS, kV);
  }
}
