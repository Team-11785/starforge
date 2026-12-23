package org.team11785.starforge.feedback.led.pattern;

import org.wpilib.hardware.led.LEDReader;
import org.wpilib.hardware.led.LEDWriter;

/** A reusable window onto part of a {@link LedPixels}, in the shape WPILib's patterns write to. */
final class PixelRangeView implements LEDReader, LEDWriter {
  private LedPixels pixels;
  private int firstIndex;
  private int length;

  void aim(LedPixels target, int first, int count) {
    pixels = target;
    firstIndex = first;
    length = count;
  }

  @Override
  public int getLength() {
    return length;
  }

  @Override
  public int getRed(int index) {
    return RgbColor.red(pixels.get(firstIndex + index));
  }

  @Override
  public int getGreen(int index) {
    return RgbColor.green(pixels.get(firstIndex + index));
  }

  @Override
  public int getBlue(int index) {
    return RgbColor.blue(pixels.get(firstIndex + index));
  }

  @Override
  public void setRGB(int index, int red, int green, int blue) {
    pixels.set(firstIndex + index, RgbColor.pack(red, green, blue));
  }
}
