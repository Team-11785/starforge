package org.team11785.starforge.swerve.io.rev;

/**
 * Drive velocity gains per wheel radian: the drive Spark's conversion factor makes it count wheel
 * radians, so these go to the Spark unchanged (kP becomes duty cycle). Not per motor rotation and
 * not per wheel rotation; the {@code per...Rotation} factories convert from those.
 *
 * @param kpVoltsPerRadPerSec volts per wheel rad/s of speed error
 * @param ksVolts volts that overcome friction
 * @param kvVoltsPerRadPerSec volts per wheel rad/s
 * @param kaVoltsPerRadPerSecSq volts per wheel rad/s² (the Spark applies kA in MAXMotion only, so
 *     velocity control ignores it; it is kept for the feedforward check)
 */
public record SparkDriveGains(
    double kpVoltsPerRadPerSec,
    double ksVolts,
    double kvVoltsPerRadPerSec,
    double kaVoltsPerRadPerSecSq) {
  private static final double RADIANS_PER_ROTATION = 2.0 * Math.PI;

  /** From gains per wheel rotation (rot/s), the units of a Phoenix drive Slot0 in this library. */
  public static SparkDriveGains perWheelRotation(double kp, double ks, double kv, double ka) {
    return new SparkDriveGains(
        kp / RADIANS_PER_ROTATION, ks, kv / RADIANS_PER_ROTATION, ka / RADIANS_PER_ROTATION);
  }

  /**
   * From gains per motor rotation (Tuner X's swerve units, or SysId run on the motor): one wheel
   * rotation is {@code driveGearRatio} motor rotations.
   */
  public static SparkDriveGains perMotorRotation(
      double kp, double ks, double kv, double ka, double driveGearRatio) {
    return perWheelRotation(kp * driveGearRatio, ks, kv * driveGearRatio, ka * driveGearRatio);
  }

  public double kvVoltsPerWheelRotPerSec() {
    return kvVoltsPerRadPerSec * RADIANS_PER_ROTATION;
  }

  public double kaVoltsPerWheelRotPerSecSq() {
    return kaVoltsPerRadPerSecSq * RADIANS_PER_ROTATION;
  }
}
