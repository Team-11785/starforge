package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.configs.Pigeon3Configuration;
import com.ctre.phoenix6.hardware.Pigeon3;

/** Applies a whole configuration to a Pigeon 3. */
public class Pigeon3ConfigurationAttempt implements PhoenixAttempt {
  private final Pigeon3 pigeon;
  private final Pigeon3Configuration configuration;

  public Pigeon3ConfigurationAttempt(Pigeon3 pigeon, Pigeon3Configuration configuration) {
    this.pigeon = pigeon;
    this.configuration = configuration;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    return pigeon.getConfigurator().apply(configuration, timeoutSeconds);
  }
}
