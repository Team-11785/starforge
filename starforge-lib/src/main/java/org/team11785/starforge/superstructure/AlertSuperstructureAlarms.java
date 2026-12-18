package org.team11785.starforge.superstructure;

import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;

/** Shows superstructure faults as WPILib error {@link Alert}s on the dashboard. */
public class AlertSuperstructureAlarms implements SuperstructureAlarms {
  private static final String NO_TEXT = "";

  private final Alert edgeAlert = new Alert(NO_TEXT, AlertType.kError);
  private final Alert homingAlert = new Alert(NO_TEXT, AlertType.kError);

  @Override
  public void edgeTimedOut(String text) {
    raise(edgeAlert, text);
  }

  @Override
  public void edgeRecovered() {
    edgeAlert.set(false);
  }

  @Override
  public void homingTimedOut(String text) {
    raise(homingAlert, text);
  }

  @Override
  public void homingRecovered() {
    homingAlert.set(false);
  }

  private static void raise(Alert alert, String text) {
    alert.setText(text);
    alert.set(true);
  }
}
