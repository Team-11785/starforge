package org.team11785.starforge.feedback.led;

/** Remembers whether segment 0 changed state in the last frame. */
class CapturingLedIO implements LedIO {
  boolean lastChanged;

  @Override
  public void show(LedFrame frame) {
    lastChanged = frame.stateChanged(0);
  }
}
