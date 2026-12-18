package org.team11785.starforge.feedback.led.pattern;

/** Packed {@code 0xRRGGBB} colors: no objects, so a buffer of them is one {@code int[]}. */
public final class RgbColor {
  public static final int OFF = 0x000000;
  public static final int WHITE = 0xFFFFFF;
  public static final int RED = 0xFF0000;
  public static final int GREEN = 0x00FF00;
  public static final int BLUE = 0x0000FF;
  public static final int YELLOW = 0xFFC800;
  public static final int ORANGE = 0xFF6400;
  public static final int PURPLE = 0x8000FF;
  public static final int CYAN = 0x00FFFF;

  private static final int CHANNEL_MAX = 0xFF;
  private static final int RED_SHIFT = 16;
  private static final int GREEN_SHIFT = 8;

  private RgbColor() {}

  public static int pack(int red, int green, int blue) {
    return (clampChannel(red) << RED_SHIFT)
        | (clampChannel(green) << GREEN_SHIFT)
        | clampChannel(blue);
  }

  public static int red(int color) {
    return (color >> RED_SHIFT) & CHANNEL_MAX;
  }

  public static int green(int color) {
    return (color >> GREEN_SHIFT) & CHANNEL_MAX;
  }

  public static int blue(int color) {
    return color & CHANNEL_MAX;
  }

  /** The color at {@code brightness} in [0, 1]. */
  public static int scaled(int color, double brightness) {
    double clamped = Math.max(0.0, Math.min(1.0, brightness));
    return pack(
        (int) Math.round(red(color) * clamped),
        (int) Math.round(green(color) * clamped),
        (int) Math.round(blue(color) * clamped));
  }

  private static int clampChannel(int value) {
    return Math.max(0, Math.min(CHANNEL_MAX, value));
  }
}
