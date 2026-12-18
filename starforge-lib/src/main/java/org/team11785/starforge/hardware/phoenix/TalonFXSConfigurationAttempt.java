package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.configs.TalonFXSConfiguration;
import com.ctre.phoenix6.hardware.TalonFXS;

/** Applies a whole configuration to a Talon FXS. */
public class TalonFXSConfigurationAttempt implements PhoenixAttempt {
  private final TalonFXS talon;
  private final TalonFXSConfiguration configuration;

  public TalonFXSConfigurationAttempt(TalonFXS talon, TalonFXSConfiguration configuration) {
    this.talon = talon;
    this.configuration = configuration;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    return talon.getConfigurator().apply(configuration, timeoutSeconds);
  }
}
