package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.hardware.TalonFX;

/** Applies a whole configuration to a Talon FX. */
public class TalonFXConfigurationAttempt implements PhoenixAttempt {
  private final TalonFX talon;
  private final TalonFXConfiguration configuration;

  public TalonFXConfigurationAttempt(TalonFX talon, TalonFXConfiguration configuration) {
    this.talon = talon;
    this.configuration = configuration;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    return talon.getConfigurator().apply(configuration, timeoutSeconds);
  }
}
