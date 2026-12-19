package org.team11785.starforge.hardware.rev;

import com.revrobotics.RelativeEncoder;

/** The motor's own encoder, counting from wherever it was last reset. */
public class MotorEncoderReader implements SparkFeedbackReader {
  private static final String SET_POSITION = "setting the position";

  private final RelativeEncoder encoder;
  private final SparkRetry retry;

  public MotorEncoderReader(RelativeEncoder encoder, SparkRetry retry) {
    this.encoder = encoder;
    this.retry = retry;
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
    return retry.retry(SET_POSITION, new SparkPositionAttempt(encoder, position));
  }
}
