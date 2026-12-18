package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.FeedbackSource;

/** Shows the endgame countdown while it runs. */
public class EndgameStatus implements FeedbackSource {
  private final EndgameCountdown countdown;
  private final FeedbackRequest request;

  public EndgameStatus(EndgameCountdown countdown, FeedbackRequest request) {
    this.countdown = countdown;
    this.request = request;
  }

  @Override
  public void update() {
    request.setActive(countdown.isRunning());
  }
}
