package org.team11785.starforge.hardware.rev;

import com.revrobotics.AbsoluteEncoder;

/**
 * A through-bore on the data port. It knows the angle at boot, so a reset does nothing: move its
 * zero with the encoder offset instead.
 */
public class AbsoluteEncoderReader implements SparkFeedbackReader {
  private final AbsoluteEncoder encoder;

  public AbsoluteEncoderReader(AbsoluteEncoder encoder) {
    this.encoder = encoder;
  }

  @Override
  public double position() {
    return encoder.getPosition();
  }

  @Override
  public double velocity() {
    return encoder.getVelocity();
  }

  @Override
  public boolean resetPosition(double position) {
    return true;
  }
}
