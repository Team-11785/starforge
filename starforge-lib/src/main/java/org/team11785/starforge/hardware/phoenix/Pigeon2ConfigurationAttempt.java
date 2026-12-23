package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.configs.Pigeon2Configuration;
import com.ctre.phoenix6.hardware.Pigeon2;

/** Applies a whole configuration to a Pigeon 2. */
public class Pigeon2ConfigurationAttempt implements PhoenixAttempt {
  private final Pigeon2 pigeon;
  private final Pigeon2Configuration configuration;

  public Pigeon2ConfigurationAttempt(Pigeon2 pigeon, Pigeon2Configuration configuration) {
    this.pigeon = pigeon;
    this.configuration = configuration;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    return pigeon.getConfigurator().apply(configuration, timeoutSeconds);
  }
}
