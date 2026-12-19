package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;
import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import edu.wpi.first.wpilibj.DriverStation;
import java.util.HashMap;
import java.util.Map;

/**
 * Raises a WPILib error {@link Alert} naming the Spark and the failed call, and prints it to the
 * Driver Station console. Each call gets one alert, made on its first failure.
 */
public class AlertSparkRetryAlarm implements SparkRetryAlarm {
  private static final String TEXT_FORMAT = "%s: %s failed after %d tries (%s)";
  private static final boolean NO_STACK_TRACE = false;

  private final String deviceName;
  private final Map<String, Alert> alertsByCall = new HashMap<>();

  /**
   * @param deviceName what the drive team sees, e.g. {@code "Elevator SPARK Flex 12"}
   */
  public AlertSparkRetryAlarm(String deviceName) {
    this.deviceName = deviceName;
  }

  @Override
  public void raise(String failedCall, REVLibError lastError) {
    Alert alert = alertsByCall.get(failedCall);
    if (alert == null) {
      alert = createAlert(failedCall, lastError);
      alertsByCall.put(failedCall, alert);
    }
    alert.set(true);
    DriverStation.reportError(alert.getText(), NO_STACK_TRACE);
  }

  private Alert createAlert(String failedCall, REVLibError lastError) {
    String text =
        String.format(TEXT_FORMAT, deviceName, failedCall, SparkRetry.MAX_ATTEMPTS, lastError);
    return new Alert(text, AlertType.kError);
  }
}
