package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.TalonFXSConfiguration;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.hardware.TalonFXS;

/**
 * Repeats device setup calls that can fail while the CAN bus is busy at boot. One instance per
 * device; when every attempt fails it tells the device's {@link RetryFailureAlarm} instead of
 * giving up silently.
 */
public class PhoenixRetry {
  static final int MAX_ATTEMPTS = 5;
  private static final double TIMEOUT_SECONDS = 0.25;
  private static final String APPLY_CONFIGURATION = "applying the configuration";
  private static final String SET_POSITION = "setting the position";
  private static final String DEVICE_NAME_FORMAT = "%s %d (%s)";

  private final RetryFailureAlarm alarm;

  public PhoenixRetry(RetryFailureAlarm alarm) {
    this.alarm = alarm;
  }

  /**
   * A retry that raises a WPILib alert naming the device.
   *
   * @param deviceKind what the device is, e.g. {@code "Steer Talon FX"}
   */
  public static PhoenixRetry forDevice(String deviceKind, int canId, String busName) {
    String deviceName = String.format(DEVICE_NAME_FORMAT, deviceKind, canId, busName);
    return new PhoenixRetry(new AlertRetryFailureAlarm(deviceName));
  }

  /** Applies the configuration of a device this class has no overload for. */
  public boolean applyConfiguration(PhoenixAttempt configurationAttempt) {
    return retry(APPLY_CONFIGURATION, configurationAttempt);
  }

  public boolean applyConfiguration(TalonFX talon, TalonFXConfiguration configuration) {
    return retry(APPLY_CONFIGURATION, new TalonFXConfigurationAttempt(talon, configuration));
  }

  public boolean applyConfiguration(TalonFXS talon, TalonFXSConfiguration configuration) {
    return retry(APPLY_CONFIGURATION, new TalonFXSConfigurationAttempt(talon, configuration));
  }

  public boolean setPosition(TalonFX talon, double mechanismRotations) {
    return retry(SET_POSITION, new TalonFXPositionAttempt(talon, mechanismRotations));
  }

  public boolean setPosition(TalonFXS talon, double mechanismRotations) {
    return retry(SET_POSITION, new TalonFXSPositionAttempt(talon, mechanismRotations));
  }

  /**
   * @return whether one of the attempts succeeded
   */
  public boolean retry(String callName, PhoenixAttempt attempt) {
    StatusCode lastStatus = StatusCode.OK;
    for (int attemptCount = 0; attemptCount < MAX_ATTEMPTS; attemptCount++) {
      lastStatus = attempt.attempt(TIMEOUT_SECONDS);
      if (lastStatus.isOK()) {
        return true;
      }
    }
    alarm.raise(callName, lastStatus);
    return false;
  }
}
