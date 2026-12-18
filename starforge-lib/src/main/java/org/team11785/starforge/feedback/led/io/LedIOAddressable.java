package org.team11785.starforge.feedback.led.io;

import edu.wpi.first.wpilibj.AddressableLED;
import edu.wpi.first.wpilibj.AddressableLEDBuffer;
import org.team11785.starforge.feedback.led.LedFrame;
import org.team11785.starforge.feedback.led.LedIO;
import org.team11785.starforge.feedback.led.pattern.LedPixels;
import org.team11785.starforge.feedback.led.pattern.RgbColor;

/**
 * One WS2812-style strip on a roboRIO PWM port. The roboRIO drives only one AddressableLED, so
 * daisy-chain every strip and split it with segments. Works unchanged in simulation, where WPILib's
 * sim GUI shows it under "Addressable LEDs".
 */
public class LedIOAddressable implements LedIO {
  private final AddressableLED strip;
  private final AddressableLEDBuffer buffer;

  public LedIOAddressable(int pwmPort, int length) {
    strip = new AddressableLED(pwmPort);
    buffer = new AddressableLEDBuffer(length);
    strip.setLength(length);
    strip.setData(buffer);
    strip.start();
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
