package org.team11785.starforge.feedback.rumble;

/** Rumble strength over time since the request started. */
public interface RumblePattern {
  /** Strength in [0, 1] at {@code secondsInState}. */
  double strengthAt(double secondsInState);

  /** True once a timed pattern has played out; the request then stops competing. */
  boolean isFinishedAt(double secondsInState);
}
