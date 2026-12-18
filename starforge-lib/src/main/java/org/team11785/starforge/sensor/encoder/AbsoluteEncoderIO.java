package org.team11785.starforge.sensor.encoder;

/** An absolute encoder. The default does nothing, which is what replay needs. */
public interface AbsoluteEncoderIO {
  default void updateInputs(AbsoluteEncoderIOInputs inputs) {}
}
