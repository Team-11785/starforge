package org.team11785.starforge.feedback.led.io;

import java.util.List;
import org.team11785.starforge.feedback.led.LedFrame;
import org.team11785.starforge.feedback.led.LedIO;
import org.team11785.starforge.feedback.led.LedSegment;

/**
 * A CTRE CANdle on Phoenix 6. Each segment gets its own animation slot, so at most eight segments.
 * Sends CAN frames only when a segment's state, progress or rendered pixels change.
 */
public class LedIOCandle implements LedIO {
  public static final int ANIMATION_SLOTS = 8;

  private final CandleSegmentWriter writer;
  private final SegmentTarget[] targets;

  public LedIOCandle(CandleOutput output, List<LedSegment> segments, int firstStripLed) {
    if (segments.size() > ANIMATION_SLOTS) {
      throw new IllegalArgumentException(
          "a CANdle has " + ANIMATION_SLOTS + " animation slots, got " + segments.size());
    }
    writer = new CandleSegmentWriter(output);
    targets = new SegmentTarget[segments.size()];
    for (int index = 0; index < targets.length; index++) {
      targets[index] = targetFor(index, segments.get(index), firstStripLed);
    }
  }

  private static SegmentTarget targetFor(int slot, LedSegment segment, int firstStripLed) {
    return new SegmentTarget(
        slot,
        firstStripLed + segment.firstIndex(),
        segment.firstIndex(),
        segment.length(),
        new CandleSegmentMemory(segment.length()));
  }

  @Override
  public void show(LedFrame frame) {
    int count = Math.min(frame.segmentCount(), targets.length);
    for (int index = 0; index < count; index++) {
      writer.write(
          targets[index], frame.state(index).pattern(), frame.stateChanged(index), frame.pixels());
    }
  }
}
