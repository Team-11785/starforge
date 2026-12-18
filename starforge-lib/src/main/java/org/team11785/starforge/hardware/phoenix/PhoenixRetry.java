package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.TalonFXSConfiguration;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.hardware.TalonFXS;

/** Repeats device setup calls that can fail while the CAN bus is busy at boot. */
public final class PhoenixRetry {
  private static final int MAX_ATTEMPTS = 5;
  private static final double TIMEOUT_SECONDS = 0.25;

  private PhoenixRetry() {}

  public static void applyConfiguration(TalonFX talon, TalonFXConfiguration configuration) {
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
      if (talon.getConfigurator().apply(configuration, TIMEOUT_SECONDS).isOK()) {
        return;
      }
    }
  }

  public static void applyConfiguration(TalonFXS talon, TalonFXSConfiguration configuration) {
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
      if (talon.getConfigurator().apply(configuration, TIMEOUT_SECONDS).isOK()) {
        return;
      }
    }
  }

  public static void setPosition(TalonFX talon, double mechanismRotations) {
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
      if (talon.setPosition(mechanismRotations, TIMEOUT_SECONDS).isOK()) {
        return;
      }
    }
  }

  public static void setPosition(TalonFXS talon, double mechanismRotations) {
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
      if (talon.setPosition(mechanismRotations, TIMEOUT_SECONDS).isOK()) {
        return;
      }
    }
  }
}
