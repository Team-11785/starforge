package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.FeedbackSource;

/** Shows the error state while any error alert is active. */
public class ErrorAlertStatus implements FeedbackSource {
  private final AlertCounts alerts;
  private final FeedbackRequest request;

  public ErrorAlertStatus(AlertCounts alerts, FeedbackRequest request) {
    this.alerts = alerts;
    this.request = request;
  }

  @Override
  public void update() {
    request.setActive(alerts.activeErrors() > 0);
  }
}
