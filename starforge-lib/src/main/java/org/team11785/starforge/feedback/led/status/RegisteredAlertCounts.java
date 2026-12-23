package org.team11785.starforge.feedback.led.status;

import java.util.List;
import org.wpilib.util.Alert;
import org.wpilib.util.Alert.Level;

/** Counts a fixed list of {@link Alert}s the robot hands in. No allocation, no NetworkTables. */
public class RegisteredAlertCounts implements AlertCounts {
  private final List<Alert> alerts;

  public RegisteredAlertCounts(List<Alert> alerts) {
    this.alerts = List.copyOf(alerts);
  }

  @Override
  public int activeErrors() {
    return countActive(Level.HIGH);
  }

  @Override
  public int activeWarnings() {
    return countActive(Level.MEDIUM);
  }

  private int countActive(Level type) {
    int count = 0;
    for (int index = 0; index < alerts.size(); index++) {
      Alert alert = alerts.get(index);
      if (alert.get() && alert.getLevel() == type) {
        count++;
      }
    }
    return count;
  }
}
