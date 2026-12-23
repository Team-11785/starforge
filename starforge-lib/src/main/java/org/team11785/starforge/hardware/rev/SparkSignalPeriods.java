package org.team11785.starforge.hardware.rev;

/**
 * How often each Spark sends the status frames Starforge reads. Sparks speak classic CAN, not CAN
 * FD, so every frame costs time on their bus: see page 27 for the load each choice adds.
 *
 * @param outputPeriodMs status 0: applied output, bus voltage, current, temperature and limit
 *     switches (REVLib default 10 ms; followers read the leader's applied output from it)
 * @param encoderPeriodMs status 2 (motor encoder) and status 5 (absolute encoder): position and
 *     velocity (REVLib default 20 ms)
 * @param faultPeriodMs status 1: faults and warnings (REVLib default 250 ms)
 */
public record SparkSignalPeriods(int outputPeriodMs, int encoderPeriodMs, int faultPeriodMs) {
  private static final int REVLIB_OUTPUT_PERIOD_MS = 10;
  private static final int REVLIB_ENCODER_PERIOD_MS = 20;
  private static final int REVLIB_FAULT_PERIOD_MS = 250;

  /** REVLib's own defaults: about 154 frames per second for each Spark that is read. */
  public static final SparkSignalPeriods REVLIB_DEFAULTS =
      new SparkSignalPeriods(
          REVLIB_OUTPUT_PERIOD_MS, REVLIB_ENCODER_PERIOD_MS, REVLIB_FAULT_PERIOD_MS);

  private static final double MILLISECONDS_PER_SECOND = 1000.0;

  /**
   * The same periods with the encoder frames at the odometry rate, so each odometry sample sees a
   * new position (a 100 Hz thread reading 20 ms frames repeats every other value).
   */
  public SparkSignalPeriods atOdometryRate(double odometryHz) {
    int odometryPeriodMs = (int) Math.round(MILLISECONDS_PER_SECOND / odometryHz);
    return new SparkSignalPeriods(outputPeriodMs, odometryPeriodMs, faultPeriodMs);
  }
}
