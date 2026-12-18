package org.team11785.starforge.sensor.encoder;

/** Writes one raw reading into the inputs through the configured conversion. */
public class AbsoluteEncoderReading {
  private final AbsoluteAngleConversion conversion;

  public AbsoluteEncoderReading(AbsoluteEncoderConfig config) {
    conversion = new AbsoluteAngleConversion(config);
  }

  public void fill(AbsoluteEncoderIOInputs inputs, double rawRotations, boolean connected) {
    inputs.rawRotations = rawRotations;
    inputs.angleRadians = conversion.toMechanismRadians(rawRotations);
    inputs.connected = connected;
  }
}
