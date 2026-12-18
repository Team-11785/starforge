package org.team11785.starforge.feedback.rumble;

/** The rumble motors of one controller, each in [0, 1]. */
public interface RumbleOutput {
  void setRumble(double left, double right);
}
