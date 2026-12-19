package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;

/**
 * Repeats Spark setup calls that can fail while the CAN bus is busy at boot, like {@code
 * PhoenixRetry}. One instance per device; when every attempt fails it tells the device's {@link
 * SparkRetryAlarm} instead of giving up silently. Each attempt waits up to the Spark's CAN timeout
 * (REVLib's {@code setCANTimeout}), not a timeout of its own.
 */
public class SparkRetry {
  static final int MAX_ATTEMPTS = 5;
  private static final String DEVICE_NAME_FORMAT = "%s %d";

  private final SparkRetryAlarm alarm;

  public SparkRetry(SparkRetryAlarm alarm) {
    this.alarm = alarm;
  }

  /**
   * A retry that raises a WPILib alert naming the device.
   *
   * @param deviceKind what the device is, e.g. {@code "Elevator SPARK Flex"}
   */
  public static SparkRetry forDevice(String deviceKind, int canId) {
    return new SparkRetry(
        new AlertSparkRetryAlarm(String.format(DEVICE_NAME_FORMAT, deviceKind, canId)));
  }

  /**
   * @return whether one of the attempts succeeded
   */
  public boolean retry(String callName, SparkAttempt attempt) {
    REVLibError lastError = REVLibError.kOk;
    for (int attemptCount = 0; attemptCount < MAX_ATTEMPTS; attemptCount++) {
      lastError = attempt.attempt();
      if (lastError == REVLibError.kOk) {
        return true;
      }
    }
    alarm.raise(callName, lastError);
    return false;
  }
}
