package org.team11785.starforge.feedback.led.io;

import org.team11785.starforge.feedback.led.LedFrame;
import org.team11785.starforge.feedback.led.LedIO;

/**
 * One REV Blinkin per segment, in segment order. A Blinkin runs its own patterns, so it shows the
 * table's pattern for the segment's state, not the rendered pixels. The PWM value is written every
 * loop because the Blinkin, like a motor controller, times out without a fresh signal.
 */
public class LedIOBlinkin implements LedIO {
  private final BlinkinSignal[] signalsBySegment;
  private final BlinkinPatternTable table;

  public LedIOBlinkin(BlinkinPatternTable table, BlinkinSignal... signalsBySegment) {
    this.table = table;
    this.signalsBySegment = signalsBySegment.clone();
  }

  @Override
  public void show(LedFrame frame) {
    int count = Math.min(frame.segmentCount(), signalsBySegment.length);
    for (int index = 0; index < count; index++) {
      signalsBySegment[index].setPwmValue(table.patternFor(frame.state(index)).pwmValue());
    }
  }
}
