package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import edu.wpi.first.wpilibj.DriverStation;
import java.util.HashMap;
import java.util.Map;

/**
 * Raises a WPILib error {@link Alert} naming the device and the failed call, and prints the same
 * text to the Driver Station console (which AdvantageKit records). Each call gets one alert, made
 * on its first failure; later failures only set it again, so a call retried every loop allocates
 * nothing.
 */
public class AlertRetryFailureAlarm implements RetryFailureAlarm {
  private static final String TEXT_FORMAT = "%s: %s failed after %d tries (%s)";
  private static final boolean NO_STACK_TRACE = false;

  private final String deviceName;
  private final Map<String, Alert> alertsByCall = new HashMap<>();

  /**
   * @param deviceName what the drive team sees, e.g. {@code "Talon FX 5 (rio)"}
   */
  public AlertRetryFailureAlarm(String deviceName) {
    this.deviceName = deviceName;
  }

  @Override
  public void raise(String failedCall, StatusCode lastStatus) {
    Alert alert = alertsByCall.get(failedCall);
    if (alert == null) {
      alert = createAlert(failedCall, lastStatus);
      alertsByCall.put(failedCall, alert);
    }
    alert.set(true);
    DriverStation.reportError(alert.getText(), NO_STACK_TRACE);
  }

  private Alert createAlert(String failedCall, StatusCode lastStatus) {
    String text =
        String.format(TEXT_FORMAT, deviceName, failedCall, PhoenixRetry.MAX_ATTEMPTS, lastStatus);
    return new Alert(text, AlertType.kError);
  }
}
