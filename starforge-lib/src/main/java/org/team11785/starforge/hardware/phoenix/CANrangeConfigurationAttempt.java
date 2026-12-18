package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.configs.CANrangeConfiguration;
import com.ctre.phoenix6.hardware.CANrange;

/** Applies a whole configuration to a CANrange. */
public class CANrangeConfigurationAttempt implements PhoenixAttempt {
  private final CANrange sensor;
  private final CANrangeConfiguration configuration;

  public CANrangeConfigurationAttempt(CANrange sensor, CANrangeConfiguration configuration) {
    this.sensor = sensor;
    this.configuration = configuration;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    return sensor.getConfigurator().apply(configuration, timeoutSeconds);
  }
}
