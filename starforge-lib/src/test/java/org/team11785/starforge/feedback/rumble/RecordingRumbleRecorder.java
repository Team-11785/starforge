package org.team11785.starforge.feedback.rumble;

/** Remembers the last recorded state. */
class RecordingRumbleRecorder implements RumbleRecorder {
  RumbleState lastState;
  double lastStrength;

  @Override
  public void record(RumbleState state, double strength) {
    lastState = state;
    lastStrength = strength;
  }
}
