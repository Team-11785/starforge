package org.team11785.starforge.feedback.rumble;

/** Remembers the last strength and how many writes there were. */
class RecordingRumbleOutput implements RumbleOutput {
  double left;
  double right;
  int writes;

  @Override
  public void setRumble(double leftStrength, double rightStrength) {
    left = leftStrength;
    right = rightStrength;
    writes++;
  }
}
