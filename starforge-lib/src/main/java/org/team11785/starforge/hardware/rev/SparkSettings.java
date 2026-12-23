package org.team11785.starforge.hardware.rev;

/**
 * Robot-wide Spark choices, the REV counterpart of {@code PhoenixSettings}.
 *
 * @param nominalVolts the voltage compensation target; the Spark's PID output is a duty cycle, so
 *     with compensation on a duty cycle of 1 is exactly this many volts and the gains convert
 * @param signals the status frame periods
 * @param loopPeriodSeconds the robot loop period, for a profile advanced on the Systemcore
 */
public record SparkSettings(
    double nominalVolts, SparkSignalPeriods signals, double loopPeriodSeconds) {
  private static final double TWELVE_VOLTS = 12.0;
  private static final double TWENTY_MILLISECONDS = 0.02;

  /** 12 V compensation, REVLib's frame periods and a 20 ms loop. */
  public static SparkSettings defaults() {
    return new SparkSettings(TWELVE_VOLTS, SparkSignalPeriods.REVLIB_DEFAULTS, TWENTY_MILLISECONDS);
  }
}
