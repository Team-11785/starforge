package org.team11785.starforge.feedback.led.io;

import org.team11785.starforge.feedback.led.LedFrame;
import org.team11785.starforge.feedback.led.LedIO;
import org.team11785.starforge.feedback.led.pattern.LedPixels;
import org.team11785.starforge.feedback.led.pattern.RgbColor;
import org.wpilib.hardware.led.AddressableLED;
import org.wpilib.hardware.led.AddressableLEDBuffer;

/**
 * One WS2812-style strip on a Systemcore I/O pin. Works unchanged in simulation, where WPILib's sim
 * GUI shows it under "Addressable LEDs".
 */
public class LedIOAddressable implements LedIO {
  private final AddressableLED strip;
  private final AddressableLEDBuffer buffer;

  public LedIOAddressable(int channel, int length) {
    strip = new AddressableLED(channel);
    buffer = new AddressableLEDBuffer(length);
    strip.setLength(length);
    strip.setData(buffer);
  }

  @Override
  public void show(LedFrame frame) {
    copyIntoBuffer(frame.pixels());
    strip.setData(buffer);
  }

  private void copyIntoBuffer(LedPixels pixels) {
    int count = Math.min(pixels.length(), buffer.getLength());
    for (int index = 0; index < count; index++) {
      int color = pixels.get(index);
      buffer.setRGB(index, RgbColor.red(color), RgbColor.green(color), RgbColor.blue(color));
    }
  }
}
