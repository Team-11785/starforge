package org.team11785.starforge.mechanism.seed;

import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import edu.wpi.first.wpilibj.DriverStation;

/**
 * Raises a WPILib error {@link Alert} for the drive team and the pit: a belt or chain skipped, so
 * the mechanism must be checked before the next match. It stays raised for the rest of the run.
 */
public class AlertBeltSkipAlarm implements BeltSkipAlarm {
  private static final String TEXT_FORMAT =
      "%s: motor encoder and external encoder split while moving; check the belt or chain";
  private static final String DETAIL_FORMAT = "%s (disagreement %.3f)";
  private static final boolean NO_STACK_TRACE = false;

  private final Alert alert;

  public AlertBeltSkipAlarm(String mechanismName) {
    alert = new Alert(String.format(TEXT_FORMAT, mechanismName), AlertType.kError);
  }

  @Override
  public void raise(double disagreement) {
    alert.set(true);
    DriverStation.reportWarning(
        String.format(DETAIL_FORMAT, alert.getText(), disagreement), NO_STACK_TRACE);
  }
}
