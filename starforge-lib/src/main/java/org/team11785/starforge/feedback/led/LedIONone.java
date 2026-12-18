package org.team11785.starforge.feedback.led;

/** No LEDs: replay, or a robot without lights. The arbiter still logs what it chose. */
public class LedIONone implements LedIO {
  @Override
  public void show(LedFrame frame) {}
}
