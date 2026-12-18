package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.hardware.CANcoder;

/** Applies a whole configuration to a CANcoder. */
public class CANcoderConfigurationAttempt implements PhoenixAttempt {
  private final CANcoder encoder;
  private final CANcoderConfiguration configuration;

  public CANcoderConfigurationAttempt(CANcoder encoder, CANcoderConfiguration configuration) {
    this.encoder = encoder;
    this.configuration = configuration;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    return encoder.getConfigurator().apply(configuration, timeoutSeconds);
  }
}
