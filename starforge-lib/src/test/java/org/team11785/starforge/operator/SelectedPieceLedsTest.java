package org.team11785.starforge.operator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.feedback.led.DiscardingLedRecorder;
import org.team11785.starforge.feedback.led.LedIOSim;
import org.team11785.starforge.feedback.led.LedSegment;
import org.team11785.starforge.feedback.led.LedState;
import org.team11785.starforge.feedback.led.LedStatus;
import org.team11785.starforge.feedback.led.pattern.RgbColor;
import org.team11785.starforge.feedback.led.pattern.SolidPattern;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;
import org.team11785.starforge.sensor.NoInputsLog;

class SelectedPieceLedsTest {
  private static final int LENGTH = 10;
  private static final int PRIORITY = 30;
  private static final LedSegment STRIP = new LedSegment("Strip", 0, LENGTH);
  private static final LedState IDLE = new LedState("Idle", 0, new SolidPattern(RgbColor.OFF));

  @Test
  void showsTheSelectedPiecesColor() {
    ScriptedInputsIO io = new ScriptedInputsIO();
    OperatorSelection selection =
        new OperatorSelection(
            TestGrids.twoTargets(), io, new OperatorSelectionIOInputs(), new NoInputsLog());
    LedIOSim strip = new LedIOSim(LENGTH);
    LedStatus leds =
        new LedStatus(
            LENGTH,
            List.of(STRIP),
            IDLE,
            strip,
            new DiscardingLedRecorder(),
            new SteppedTestClock());
    leds.addSource(new SelectedPieceLeds(selection, leds, PRIORITY));

    selection.refresh();
    leds.update();
    assertEquals(RgbColor.OFF, strip.colorAt(0));

    io.choose(TestGrids.LOW, TestGrids.BALL);
    selection.refresh();
    leds.update();
    assertEquals(RgbColor.ORANGE, strip.colorAt(0));
    assertEquals("Piece:Ball", leds.shownState(STRIP).name());

    io.choose(TestGrids.HIGH, TestGrids.BOX);
    selection.refresh();
    leds.update();
    assertEquals(RgbColor.BLUE, strip.colorAt(LENGTH - 1));
  }
}
