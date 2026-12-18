package org.team11785.starforge.swerve.steer;

/**
 * The Motion Magic Expo profile constants the steer Talons are configured with, shared by the Talon
 * module IOs and the sim so both profile the same move.
 */
public final class SteerExpoConstants {
  /** Expo kV in volts per mechanism rot/s is this times the steer gear ratio. */
  public static final double KV_PER_GEAR_RATIO = 0.12;

  /** Expo kA in volts per mechanism rot/s². */
  public static final double KA_VOLTS_PER_ROT_PER_SEC_SQ = 0.1;

  /** The Motion Magic cruise velocity cap is this many motor rotations per second. */
  public static final double CRUISE_MOTOR_ROTATIONS_PER_SEC = 100.0;

  /** The Motion Magic acceleration reaches cruise velocity in this time. */
  public static final double SECONDS_TO_CRUISE = 0.100;

  private SteerExpoConstants() {}

  public static double kvVoltsPerRotPerSec(double steerGearRatio) {
    return KV_PER_GEAR_RATIO * steerGearRatio;
  }

  public static double cruiseVelocityRotPerSec(double steerGearRatio) {
    return CRUISE_MOTOR_ROTATIONS_PER_SEC / steerGearRatio;
  }

  public static double accelerationRotPerSecSq(double steerGearRatio) {
    return cruiseVelocityRotPerSec(steerGearRatio) / SECONDS_TO_CRUISE;
  }

  /** The same profile limits per radian, for the sim. */
  public static SteerExpoLimits limitsPerRadian(double steerGearRatio) {
    return SteerExpoLimits.fromPhoenixPerRotation(
        kvVoltsPerRotPerSec(steerGearRatio), KA_VOLTS_PER_ROT_PER_SEC_SQ);
  }
}
