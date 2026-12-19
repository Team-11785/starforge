package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;
import com.revrobotics.RelativeEncoder;

/** Sets the motor encoder's position, in mechanism units. */
public class SparkPositionAttempt implements SparkAttempt {
  private final RelativeEncoder encoder;
  private final double position;

  public SparkPositionAttempt(RelativeEncoder encoder, double position) {
    this.encoder = encoder;
    this.position = position;
  }

  @Override
  public REVLibError attempt() {
    return encoder.setPosition(position);
  }
}
