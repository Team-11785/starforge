package org.team11785.starforge.feedback.rumble;

/** Where the chosen rumble is recorded. {@code state} is null when nothing rumbles. */
public interface RumbleRecorder {
  void record(RumbleState state, double strength);
}
