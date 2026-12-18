package org.team11785.starforge.feedback.led.pattern;

/**
 * The whole strip as packed {@code 0xRRGGBB} colors, one {@code int} per LED, reused every loop.
 */
public final class LedPixels {
  private final int[] colors;

  public LedPixels(int length) {
    if (length <= 0) {
      throw new IllegalArgumentException("length must be positive: " + length);
    }
    colors = new int[length];
  }

  public int length() {
    return colors.length;
  }

  public int get(int index) {
    return colors[index];
  }

  public void set(int index, int color) {
    colors[index] = color;
  }

  public void fill(int firstIndex, int count, int color) {
    int end = firstIndex + count;
    for (int index = firstIndex; index < end; index++) {
      colors[index] = color;
    }
  }

  /** Copies {@code count} LEDs from {@code firstIndex} into the start of {@code target}. */
  public void copyRange(int firstIndex, int count, int[] target) {
    System.arraycopy(colors, firstIndex, target, 0, count);
  }

  /** Whether {@code count} LEDs from {@code firstIndex} equal the start of {@code other}. */
  public boolean rangeEquals(int firstIndex, int count, int[] other) {
    for (int offset = 0; offset < count; offset++) {
      if (colors[firstIndex + offset] != other[offset]) {
        return false;
      }
    }
    return true;
  }
}
