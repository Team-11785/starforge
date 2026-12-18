package org.team11785.starforge.feedback.led;

/** Where the chosen LED frame goes: a strip, a CANdle, Blinkins, the sim, or nowhere. */
public interface LedIO {
  /** Called once per loop by {@link LedStatus#update()}. Must not allocate. */
  void show(LedFrame frame);
}
