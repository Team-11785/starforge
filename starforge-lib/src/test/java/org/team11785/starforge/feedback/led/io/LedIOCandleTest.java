package org.team11785.starforge.feedback.led.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.ManualClock;
import org.team11785.starforge.feedback.led.DiscardingLedRecorder;
import org.team11785.starforge.feedback.led.LedSegment;
import org.team11785.starforge.feedback.led.LedState;
import org.team11785.starforge.feedback.led.LedStatus;
import org.team11785.starforge.feedback.led.pattern.BlinkPattern;
import org.team11785.starforge.feedback.led.pattern.ProgressBarPattern;
import org.team11785.starforge.feedback.led.pattern.RgbColor;
import org.team11785.starforge.feedback.led.pattern.SolidPattern;

class LedIOCandleTest {
  private static final int FIRST_STRIP_LED = 8;
  private static final LedSegment LOW = new LedSegment("Low", 0, 4);
  private static final LedSegment HIGH = new LedSegment("High", 4, 4);
  private static final LedState IDLE = new LedState("Idle", 0, new SolidPattern(RgbColor.WHITE));

  private ManualClock clock;
  private RecordingCandleOutput output;
  private LedStatus leds;
  private StepProgress progress;

  @BeforeEach
  void setUp() {
    clock = new ManualClock();
    output = new RecordingCandleOutput();
    progress = new StepProgress();
    List<LedSegment> segments = List.of(LOW, HIGH);
    leds =
        new LedStatus(
            8,
            segments,
            IDLE,
            new LedIOCandle(output, segments, FIRST_STRIP_LED),
            new DiscardingLedRecorder(),
            clock);
  }

  @Test
  void solidIsSentOnceAfterStoppingTheSlot() {
    leds.update();
    leds.update();
    assertEquals(
        List.of("stop slot 0", "solid 8-11 #FFFFFF00", "stop slot 1", "solid 12-15 #FFFFFF00"),
        output.sent);
  }

  @Test
  void blinkRunsOnTheCandleAsAStrobe() {
    LedState blink = new LedState("Blink", 5, new BlinkPattern(RgbColor.RED, RgbColor.OFF, 0.5));
    leds.update();
    output.sent.clear();
    leds.request(blink, HIGH).setActive(true);
    leds.update();
    leds.update();
    assertEquals(List.of("stop slot 1", "strobe slot 1 4.0 Hz"), output.sent);
  }

  @Test
  void progressBarIsResentOnlyWhenTheFillChanges() {
    LedState bar =
        new LedState("Bar", 5, new ProgressBarPattern(RgbColor.GREEN, RgbColor.OFF, progress));
    FeedbackRequest request = leds.request(bar, LOW);
    leds.update();
    output.sent.clear();
    request.setActive(true);
    progress.value = 0.5;
    leds.update();
    leds.update();
    assertEquals(
        List.of("stop slot 0", "solid 8-9 #00FF0000", "solid 10-11 #00000000"), output.sent);
    output.sent.clear();
    progress.value = 1.0;
    leds.update();
    assertEquals(List.of("solid 8-11 #00FF0000"), output.sent);
  }

  @Test
  void moreSegmentsThanSlotsIsRejected() {
    boolean rejected = false;
    try {
      new LedIOCandle(output, nineSegments(), FIRST_STRIP_LED);
    } catch (IllegalArgumentException expected) {
      rejected = true;
    }
    assertTrue(rejected);
  }

  private static List<LedSegment> nineSegments() {
    LedSegment[] segments = new LedSegment[LedIOCandle.ANIMATION_SLOTS + 1];
    for (int index = 0; index < segments.length; index++) {
      segments[index] = new LedSegment("S" + index, index, 1);
    }
    return List.of(segments);
  }
}
