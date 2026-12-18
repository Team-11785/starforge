package org.team11785.starforge.feedback.led.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.feedback.ManualClock;
import org.team11785.starforge.feedback.led.DiscardingLedRecorder;
import org.team11785.starforge.feedback.led.LedSegment;
import org.team11785.starforge.feedback.led.LedState;
import org.team11785.starforge.feedback.led.LedStatus;
import org.team11785.starforge.feedback.led.status.DefaultLedStates;

class LedIOBlinkinTest {
  private static final double EPSILON = 1e-9;
  private static final LedSegment FRONT = new LedSegment("Front", 0, 1);
  private static final LedSegment BACK = new LedSegment("Back", 1, 1);

  @Test
  void eachSegmentShowsItsStatesBlinkinPattern() {
    DefaultLedStates states = new DefaultLedStates(new StepProgress());
    RecordingBlinkinSignal front = new RecordingBlinkinSignal();
    RecordingBlinkinSignal back = new RecordingBlinkinSignal();
    LedIOBlinkin io = new LedIOBlinkin(DefaultBlinkinPatterns.tableFor(states), front, back);
    LedStatus leds =
        new LedStatus(
            2,
            List.of(FRONT, BACK),
            states.idle(),
            io,
            new DiscardingLedRecorder(),
            new ManualClock());

    leds.request(states.pieceHeld(), BACK).setActive(true);
    leds.update();

    assertEquals(BlinkinPattern.DARK_GRAY.pwmValue(), front.lastValue, EPSILON);
    assertEquals(BlinkinPattern.GREEN.pwmValue(), back.lastValue, EPSILON);
  }

  @Test
  void anUnlistedStateShowsTheFallback() {
    BlinkinPatternTable table = new BlinkinPatternTable(BlinkinPattern.BLACK);
    LedState unknown = new DefaultLedStates(new StepProgress()).aligned();
    assertEquals(BlinkinPattern.BLACK, table.patternFor(unknown));
  }
}
