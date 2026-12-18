package org.team11785.starforge.feedback.led;

import java.util.List;

/** Rejects a segment layout that leaves the strip or overlaps itself, at startup. */
final class SegmentLayoutCheck {
  private SegmentLayoutCheck() {}

  static void requireFitsWithoutOverlap(int stripLength, List<LedSegment> segments) {
    if (segments.isEmpty()) {
      throw new IllegalArgumentException("an LED strip needs at least one segment");
    }
    for (int index = 0; index < segments.size(); index++) {
      LedSegment segment = segments.get(index);
      requireOnStrip(stripLength, segment);
      requireNoOverlapAfter(segments, index);
    }
  }

  private static void requireOnStrip(int stripLength, LedSegment segment) {
    if (segment.endIndexExclusive() > stripLength) {
      throw new IllegalArgumentException(
          "segment " + segment.name() + " ends past the strip's " + stripLength + " LEDs");
    }
  }

  private static void requireNoOverlapAfter(List<LedSegment> segments, int index) {
    LedSegment segment = segments.get(index);
    for (int other = index + 1; other < segments.size(); other++) {
      if (segment.overlaps(segments.get(other))) {
        throw new IllegalArgumentException(
            "segments " + segment.name() + " and " + segments.get(other).name() + " overlap");
      }
    }
  }
}
