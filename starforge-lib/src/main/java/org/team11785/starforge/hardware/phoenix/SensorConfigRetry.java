package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.CANrangeConfiguration;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.CANrange;

/**
 * Repeats sensor configuration calls that can fail while the CAN bus is busy at boot, like {@code
 * PhoenixRetry} does for Talon FX motors.
 */
public final class SensorConfigRetry {
  private static final int MAX_ATTEMPTS = 5;
  private static final double TIMEOUT_SECONDS = 0.25;

  private SensorConfigRetry() {}

  public static void apply(CANrange sensor, CANrangeConfiguration configuration) {
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
      if (sensor.getConfigurator().apply(configuration, TIMEOUT_SECONDS).isOK()) {
        return;
      }
    }
  }

  public static void apply(CANcoder encoder, CANcoderConfiguration configuration) {
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
      if (encoder.getConfigurator().apply(configuration, TIMEOUT_SECONDS).isOK()) {
        return;
      }
    }
  }
}
