package org.team11785.starforge.swerve.odometry;

/**
 * How fast wheel odometry loses track of position, as a random walk, and how much a slip adds.
 *
 * @param metersPerRootMeter drift per root meter driven
 * @param metersPerRootSecond drift while still, so a bump the wheels never saw is corrected in time
 * @param slipVariancePerMeter variance (m²) added per meter the wheels slipped
 * @param ignoredSlipMetersPerSecond wheel and gyro disagree this much without slipping
 */
public record WheelDrift(
    double metersPerRootMeter,
    double metersPerRootSecond,
    double slipVariancePerMeter,
    double ignoredSlipMetersPerSecond) {
  /** About 13 cm after 10 m driven, typical for swerve on carpet. */
  public static final WheelDrift TYPICAL = new WheelDrift(0.04, 0.005, 0.1, 0.15);

  /** The position variance (m²) one odometry sample adds. */
  public double varianceOf(double seconds, double drivenMeters, double slippedMeters) {
    double countedSlip = Math.max(0.0, slippedMeters - ignoredSlipMetersPerSecond * seconds);
    return metersPerRootMeter * metersPerRootMeter * drivenMeters
        + metersPerRootSecond * metersPerRootSecond * seconds
        + slipVariancePerMeter * countedSlip;
  }
}
