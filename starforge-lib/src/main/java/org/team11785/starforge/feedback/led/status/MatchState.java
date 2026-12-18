package org.team11785.starforge.feedback.led.status;

/** The parts of the Driver Station state the LEDs react to. */
public interface MatchState {
  boolean isEnabled();

  boolean isTeleop();

  /** Seconds left in the current period, or a negative number when unknown. */
  double matchTimeSeconds();

  boolean isRedAlliance();

  boolean isBlueAlliance();
}
