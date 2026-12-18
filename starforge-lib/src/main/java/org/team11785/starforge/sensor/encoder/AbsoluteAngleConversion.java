package org.team11785.starforge.sensor.encoder;

/**
 * Raw sensor rotations to mechanism radians and back: subtract the offset, apply the inversion,
 * divide by the ratio, then wrap.
 */
public class AbsoluteAngleConversion {
  private static final double FULL_TURN_RADIANS = 2.0 * Math.PI;
  private static final double ONE_ROTATION = 1.0;

  private final AbsoluteEncoderConfig config;
  private final double direction;
  private final double periodRadians;

  public AbsoluteAngleConversion(AbsoluteEncoderConfig config) {
    this.config = config;
    direction = config.inverted() ? -1.0 : 1.0;
    periodRadians = FULL_TURN_RADIANS / config.sensorToMechanismRatio();
  }

  public double toMechanismRadians(double rawRotations) {
    double sensorRotations = direction * (rawRotations - config.offsetRotations());
    double unwrapped = sensorRotations * FULL_TURN_RADIANS / config.sensorToMechanismRatio();
    return config.wrap().wrap(unwrapped, periodRadians);
  }

  /** What the sensor reads, in [0, 1) rotations, with the mechanism at an angle. */
  public double toRawRotations(double mechanismRadians) {
    double sensorRotations = mechanismRadians * config.sensorToMechanismRatio() / FULL_TURN_RADIANS;
    double raw = direction * sensorRotations + config.offsetRotations();
    return raw - ONE_ROTATION * Math.floor(raw / ONE_ROTATION);
  }
}
