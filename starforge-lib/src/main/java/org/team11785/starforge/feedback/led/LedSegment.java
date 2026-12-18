package org.team11785.starforge.feedback.led;

/** A named run of LEDs on the strip: {@code length} LEDs starting at {@code firstIndex}. */
public record LedSegment(String name, int firstIndex, int length) {
  public LedSegment {
    if (firstIndex < 0 || length <= 0) {
      throw new IllegalArgumentException(
          "segment " + name + " needs firstIndex >= 0 and length > 0");
    }
  }

  public int endIndexExclusive() {
    return firstIndex + length;
  }

  public boolean overlaps(LedSegment other) {
    return firstIndex < other.endIndexExclusive() && other.firstIndex < endIndexExclusive();
  }
}
