package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.FeedbackSource;

/**
 * While disabled, shows the alliance color: "robot ready" when no error or warning alert is active,
 * plain "disabled" otherwise. Clears both once enabled.
 */
public class DisabledStatus implements FeedbackSource {
  private final MatchState match;
  private final AlertCounts alerts;
  private final AllianceRequests notReady;
  private final AllianceRequests ready;

  public DisabledStatus(
      MatchState match, AlertCounts alerts, AllianceRequests notReady, AllianceRequests ready) {
    this.match = match;
    this.alerts = alerts;
    this.notReady = notReady;
    this.ready = ready;
  }

  @Override
  public void update() {
    if (match.isEnabled()) {
      notReady.clearAll();
      ready.clearAll();
      return;
    }
    showDisabled(isReady());
  }

  private boolean isReady() {
    return alerts.activeErrors() == 0 && alerts.activeWarnings() == 0;
  }

  private void showDisabled(boolean isReady) {
    AllianceRequests shown = isReady ? ready : notReady;
    AllianceRequests hidden = isReady ? notReady : ready;
    hidden.clearAll();
    shown.showFor(match);
  }
}
