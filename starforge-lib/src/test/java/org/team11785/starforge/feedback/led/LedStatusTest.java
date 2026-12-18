package org.team11785.starforge.feedback.led;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.ManualClock;
import org.team11785.starforge.feedback.led.pattern.BlinkPattern;
import org.team11785.starforge.feedback.led.pattern.RgbColor;
import org.team11785.starforge.feedback.led.pattern.SolidPattern;

class LedStatusTest {
  private static final int STRIP_LENGTH = 30;
  private static final LedSegment LEFT = new LedSegment("Left", 0, 10);
  private static final LedSegment MIDDLE = new LedSegment("Middle", 10, 10);
  private static final LedSegment RIGHT = new LedSegment("Right", 20, 10);
  private static final LedState IDLE = solid("Idle", 0, RgbColor.WHITE);
  private static final LedState INTAKING = solid("Intaking", 20, RgbColor.ORANGE);
  private static final LedState PIECE = solid("Piece", 30, RgbColor.GREEN);
  private static final LedState ERROR = solid("Error", 80, RgbColor.RED);

  private ManualClock clock;
  private RecordingLedRecorder recorder;
  private LedIOSim io;
  private LedStatus leds;

  private static LedState solid(String name, int priority, int color) {
    return new LedState(name, priority, new SolidPattern(color));
  }

  @BeforeEach
  void setUp() {
    clock = new ManualClock();
    recorder = new RecordingLedRecorder();
    io = new LedIOSim(STRIP_LENGTH);
    leds = new LedStatus(STRIP_LENGTH, List.of(LEFT, MIDDLE, RIGHT), IDLE, io, recorder, clock);
  }

  @Test
  void showsIdleWhenNothingIsRequested() {
    leds.update();
    assertSame(IDLE, leds.shownState(MIDDLE));
    assertEquals(RgbColor.WHITE, io.colorAt(15));
  }

  @Test
  void highestPriorityWinsOnItsSegmentOnly() {
    FeedbackRequest intaking = leds.request(INTAKING, MIDDLE);
    FeedbackRequest piece = leds.request(PIECE, MIDDLE);
    intaking.setActive(true);
    piece.setActive(true);
    leds.update();
    assertSame(PIECE, leds.shownState(MIDDLE));
    assertSame(IDLE, leds.shownState(LEFT));
    assertEquals(RgbColor.GREEN, io.colorAt(10));
    assertEquals(RgbColor.WHITE, io.colorAt(9));
  }

  @Test
  void aRequestWithNoSegmentCoversTheWholeStrip() {
    leds.request(ERROR).setActive(true);
    leds.update();
    assertSame(ERROR, leds.shownState(LEFT));
    assertSame(ERROR, leds.shownState(RIGHT));
  }

  @Test
  void fallsBackWhenTheWinnerExpires() {
    leds.request(INTAKING, LEFT).setActive(true);
    leds.request(ERROR, LEFT).activateFor(1.0);
    leds.update();
    assertSame(ERROR, leds.shownState(LEFT));
    clock.advanceSeconds(1.5);
    leds.update();
    assertSame(INTAKING, leds.shownState(LEFT));
  }

  @Test
  void recordsTheChosenStatePerSegment() {
    leds.request(PIECE, RIGHT).setActive(true);
    leds.update();
    assertSame(IDLE, recorder.lastStates[0]);
    assertSame(PIECE, recorder.lastStates[2]);
    assertEquals(RgbColor.GREEN, recorder.lastFirstPixels[2]);
  }

  @Test
  void blinkPhaseCountsFromTheRequestStart() {
    LedState blink = new LedState("Blink", 50, new BlinkPattern(RgbColor.RED, RgbColor.OFF, 1.0));
    FeedbackRequest request = leds.request(blink, LEFT);
    clock.advanceSeconds(0.3);
    request.setActive(true);
    leds.update();
    assertEquals(RgbColor.RED, io.colorAt(0));
    clock.advanceSeconds(0.6);
    leds.update();
    assertEquals(RgbColor.OFF, io.colorAt(0));
  }

  @Test
  void frameMarksAChangeOnlyOnTheFirstLoopOfAState() {
    CapturingLedIO capture = new CapturingLedIO();
    LedStatus status = new LedStatus(STRIP_LENGTH, List.of(LEFT), IDLE, capture, recorder, clock);
    status.update();
    assertTrue(capture.lastChanged);
    status.update();
    assertFalse(capture.lastChanged);
    status.request(PIECE, LEFT).setActive(true);
    status.update();
    assertTrue(capture.lastChanged);
  }

  @Test
  void rejectsOverlappingSegments() {
    LedSegment overlapping = new LedSegment("Overlap", 5, 10);
    assertTrue(isRejected(List.of(LEFT, overlapping)));
  }

  @Test
  void rejectsASegmentPastTheEndOfTheStrip() {
    LedSegment tooLong = new LedSegment("TooLong", 25, 10);
    assertTrue(isRejected(List.of(tooLong)));
  }

  private boolean isRejected(List<LedSegment> layout) {
    try {
      new LedStatus(STRIP_LENGTH, layout, IDLE, io, recorder, clock);
      return false;
    } catch (IllegalArgumentException expected) {
      return true;
    }
  }
}
