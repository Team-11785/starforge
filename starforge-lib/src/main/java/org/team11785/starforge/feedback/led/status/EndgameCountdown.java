package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.led.pattern.ProgressSource;

/** The endgame as a draining bar: 1 when it starts, 0 at the buzzer. */
public class EndgameCountdown implements ProgressSource {
  public static final double DEFAULT_ENDGAME_SECONDS = 20;

  private final MatchState match;
  private final double endgameSeconds;

  public EndgameCountdown(MatchState match, double endgameSeconds) {
    this.match = match;
    this.endgameSeconds = endgameSeconds;
  }

  public boolean isRunning() {
    double secondsLeft = match.matchTimeSeconds();
    return match.isEnabled()
        && match.isTeleop()
        && secondsLeft > 0
        && secondsLeft <= endgameSeconds;
  }

  @Override
  public double fraction() {
    return Math.max(0.0, Math.min(1.0, match.matchTimeSeconds() / endgameSeconds));
  }
}
