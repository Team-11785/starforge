package org.team11785.starforge.swerve.io.rev;

/** Where a Spark module's absolute steer angle comes from. */
public enum SteerEncoderType {
  /**
   * A through-bore on the steer Spark's data port, which the Spark closes its loop on (MAXSwerve).
   */
  SPARK_DATA_PORT,
  /**
   * A CANcoder that seeds the steer motor's encoder at boot; the Spark steers on its motor encoder.
   */
  CANCODER
}
