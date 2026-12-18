package org.team11785.starforge.feedback.led.io;

import com.ctre.phoenix6.signals.RGBWColor;
import org.team11785.starforge.feedback.led.pattern.RgbColor;

/**
 * Phoenix's {@link RGBWColor} is immutable, so each new color is an object. This keeps the last few
 * so the colors a robot repeats (its states' colors) are created once.
 */
final class CandleColorCache {
  private static final int CAPACITY = 32;

  private final int[] packedColors = new int[CAPACITY];
  private final RGBWColor[] colors = new RGBWColor[CAPACITY];
  private int nextSlot;

  RGBWColor colorFor(int packed) {
    for (int slot = 0; slot < CAPACITY; slot++) {
      if (colors[slot] != null && packedColors[slot] == packed) {
        return colors[slot];
      }
    }
    return remember(packed);
  }

  private RGBWColor remember(int packed) {
    RGBWColor color =
        new RGBWColor(RgbColor.red(packed), RgbColor.green(packed), RgbColor.blue(packed));
    packedColors[nextSlot] = packed;
    colors[nextSlot] = color;
    nextSlot = (nextSlot + 1) % CAPACITY;
    return color;
  }
}
