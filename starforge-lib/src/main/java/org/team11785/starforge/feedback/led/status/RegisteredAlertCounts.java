package org.team11785.starforge.feedback.led.status;

import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import java.util.List;

/** Counts a fixed list of {@link Alert}s the robot hands in. No allocation, no NetworkTables. */
public class RegisteredAlertCounts implements AlertCounts {
  private final List<Alert> alerts;

  public RegisteredAlertCounts(List<Alert> alerts) {
    this.alerts = List.copyOf(alerts);
  }

  @Override
  public int activeErrors() {
    return countActive(AlertType.kError);
  }

  @Override
  public int activeWarnings() {
    return countActive(AlertType.kWarning);
  }

  private int countActive(AlertType type) {
    int count = 0;
    for (int index = 0; index < alerts.size(); index++) {
      Alert alert = alerts.get(index);
      if (alert.get() && alert.getType() == type) {
        count++;
      }
    }
    return count;
  }
}
