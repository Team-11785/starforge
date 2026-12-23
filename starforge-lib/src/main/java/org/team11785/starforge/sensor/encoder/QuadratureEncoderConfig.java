package org.team11785.starforge.sensor.encoder;

/**
 * A quadrature encoder on two Systemcore DIOs, decoded 4x.
 *
 * @param channelA the A-phase DIO
 * @param channelB the B-phase DIO
 * @param cyclesPerRevolution quadrature cycles per sensor rotation (2048 for a REV Through Bore)
 * @param mechanismUnitsPerSensorRotation meters or radians the mechanism moves per sensor rotation
 * @param inverted whether the count runs backwards
 */
public record QuadratureEncoderConfig(
    int channelA,
    int channelB,
    double cyclesPerRevolution,
    double mechanismUnitsPerSensorRotation,
    boolean inverted) {
  /** WPILib's distance per pulse: its 4x-decoded count is reported in cycles. */
  public double distancePerPulse() {
    return mechanismUnitsPerSensorRotation / cyclesPerRevolution;
  }
}
