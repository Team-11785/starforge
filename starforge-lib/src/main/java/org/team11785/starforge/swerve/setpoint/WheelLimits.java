package org.team11785.starforge.swerve.setpoint;

/**
 * How hard one wheel can push the robot, as accelerations.
 *
 * @param gripMetersPerSecSq the hardest the carpet can push in any direction before the tread slips
 * @param topSpeedMetersPerSec where the motor has no push left
 * @param motorTimeConstantSeconds drive kA / kV: how long a full-voltage motor takes to close 63%
 *     of the gap to its top speed
 */
public record WheelLimits(
    double gripMetersPerSecSq, double topSpeedMetersPerSec, double motorTimeConstantSeconds) {
  private static final double GRAVITY_METERS_PER_SEC_SQ = 9.80665;

  /**
   * @param coefficientOfFriction the tread on carpet
   * @param shareOfGrip how much of the grip to use, 0 to 1; what is left covers a worn tread, a
   *     light corner and defense
   */
  public static WheelLimits forTread(
      double coefficientOfFriction,
      double shareOfGrip,
      double topSpeedMetersPerSec,
      double motorTimeConstantSeconds) {
    return new WheelLimits(
        coefficientOfFriction * GRAVITY_METERS_PER_SEC_SQ * shareOfGrip,
        topSpeedMetersPerSec,
        motorTimeConstantSeconds);
  }

  /** Limits with something to spare, for a plan the drive still has to correct. */
  public WheelLimits share(double share) {
    return new WheelLimits(
        gripMetersPerSecSq * share, topSpeedMetersPerSec * share, motorTimeConstantSeconds);
  }

  /** How fast the motor can still speed the wheel up; braking has no such limit. */
  public double motorAccelerationAt(double speedMetersPerSec) {
    return Math.max(0.0, topSpeedMetersPerSec - speedMetersPerSec) / motorTimeConstantSeconds;
  }
}
