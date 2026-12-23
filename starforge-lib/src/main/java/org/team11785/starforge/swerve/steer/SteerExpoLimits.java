package org.team11785.starforge.swerve.steer;

/**
 * The Motion Magic Expo constants per radian, the units the sim steer profile works in.
 *
 * <p>Phoenix builds its exponential profile from these as the voltage model {@code V = kV·v +
 * kA·a}: with the supply voltage as the limit, the profile's top speed is {@code V / kV} and its
 * acceleration limit at rest is {@code V / kA}. That is exactly WPILib's {@code
 * ExponentialProfile.Constraints.fromCharacteristics(maxVolts, kV, kA)}. The separate
 * cruise-velocity cap is not modeled; the Talon IOs set it to the same speed the kV model already
 * allows.
 *
 * @param kvVoltSecondsPerRadian volts per rad/s
 * @param kaVoltSecondsSquaredPerRadian volts per rad/s²
 */
public record SteerExpoLimits(double kvVoltSecondsPerRadian, double kaVoltSecondsSquaredPerRadian) {
  private static final double RADIANS_PER_ROTATION = 2.0 * Math.PI;

  /** Converts Phoenix Expo kV and kA, per mechanism rotation, to per radian. */
  public static SteerExpoLimits fromPhoenixPerRotation(
      double kvVoltsPerRotPerSec, double kaVoltsPerRotPerSecSq) {
    return new SteerExpoLimits(
        kvVoltsPerRotPerSec / RADIANS_PER_ROTATION, kaVoltsPerRotPerSecSq / RADIANS_PER_ROTATION);
  }
}
