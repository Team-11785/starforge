package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.FeedbackRequest;

/** One request per alliance color, of which at most one is active. */
public record AllianceRequests(FeedbackRequest red, FeedbackRequest blue, FeedbackRequest unknown) {
  public void showFor(MatchState match) {
    boolean isRed = match.isRedAlliance();
    boolean isBlue = match.isBlueAlliance();
    red.setActive(isRed);
    blue.setActive(isBlue);
    unknown.setActive(!isRed && !isBlue);
  }

  public void clearAll() {
    red.clear();
    blue.clear();
    unknown.clear();
  }
}
