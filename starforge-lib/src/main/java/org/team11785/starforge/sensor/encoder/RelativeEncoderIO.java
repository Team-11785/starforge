package org.team11785.starforge.sensor.encoder;

/** A relative encoder. The default does nothing, which is what replay needs. */
public interface RelativeEncoderIO {
  default void updateInputs(RelativeEncoderIOInputs inputs) {}

  /** Sets what the encoder reads now. */
  default void resetPosition(double position) {}
}
