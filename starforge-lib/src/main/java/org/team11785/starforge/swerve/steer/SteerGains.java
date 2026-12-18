package org.team11785.starforge.swerve.steer;

/**
 * The steer position loop's gains per radian, the units the sim steer controller works in.
 *
 * @param kpVoltsPerRadian volts per radian of angle error
 * @param kdVoltSecondsPerRadian volts per rad/s of angle error change
 * @param ksVolts volts that just overcome steer friction, pushed toward the closed-loop output
 * @param kvVoltSecondsPerRadian volts per rad/s of profile velocity
 * @param kaVoltSecondsSquaredPerRadian volts per rad/s² of profile acceleration
 */
public record SteerGains(
    double kpVoltsPerRadian,
    double kdVoltSecondsPerRadian,
    double ksVolts,
    double kvVoltSecondsPerRadian,
    double kaVoltSecondsSquaredPerRadian) {
  private static final double RADIANS_PER_ROTATION = 2.0 * Math.PI;

  /**
   * Converts Phoenix Slot0 steer gains, which are per mechanism rotation, to per radian. kS is in
   * volts in both, so it carries over unchanged. kV and kA scale like kD.
   */
  public static SteerGains fromPhoenixPerRotation(
      double kpVoltsPerRotation,
      double kdVoltSecondsPerRotation,
      double ksVolts,
      double kvVoltSecondsPerRotation,
      double kaVoltSecondsSquaredPerRotation) {
    return new SteerGains(
        kpVoltsPerRotation / RADIANS_PER_ROTATION,
        kdVoltSecondsPerRotation / RADIANS_PER_ROTATION,
        ksVolts,
        kvVoltSecondsPerRotation / RADIANS_PER_ROTATION,
        kaVoltSecondsSquaredPerRotation / RADIANS_PER_ROTATION);
  }
}
