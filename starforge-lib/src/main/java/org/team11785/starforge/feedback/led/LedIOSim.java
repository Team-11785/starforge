package org.team11785.starforge.feedback.led;

import org.team11785.starforge.feedback.led.pattern.LedPixels;

/**
 * Keeps a copy of the last frame in memory, for tests and for a simulated robot whose real LEDs are
 * a CANdle or Blinkin. For an AddressableLED strip, use {@code LedIOAddressable} in sim too:
 * WPILib's sim GUI draws it.
 */
public class LedIOSim implements LedIO {
  private final LedPixels shown;
  private int framesShown;

  public LedIOSim(int stripLength) {
    shown = new LedPixels(stripLength);
  }

  @Override
  public void show(LedFrame frame) {
    LedPixels pixels = frame.pixels();
    int count = Math.min(pixels.length(), shown.length());
    for (int index = 0; index < count; index++) {
      shown.set(index, pixels.get(index));
    }
    framesShown++;
  }

  public int colorAt(int index) {
    return shown.get(index);
  }

  public int framesShown() {
    return framesShown;
  }
}
