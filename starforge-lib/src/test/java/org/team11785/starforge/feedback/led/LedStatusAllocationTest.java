package org.team11785.starforge.feedback.led;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.ManualClock;
import org.team11785.starforge.feedback.led.pattern.BlinkPattern;
import org.team11785.starforge.feedback.led.pattern.BreathePattern;
import org.team11785.starforge.feedback.led.pattern.ChasePattern;
import org.team11785.starforge.feedback.led.pattern.LedPattern;
import org.team11785.starforge.feedback.led.pattern.ProgressBarPattern;
import org.team11785.starforge.feedback.led.pattern.RgbColor;
import org.team11785.starforge.feedback.led.pattern.SolidPattern;

/**
 * The arbiter's per-loop cost: 120 LEDs, 3 segments, 10,000 loops with every pattern in play and
 * requests switching. Measures bytes allocated by this thread with HotSpot's {@link ThreadMXBean}
 * and prints the time per loop.
 */
class LedStatusAllocationTest {
  private static final int STRIP_LENGTH = 120;
  private static final int LOOPS = 10_000;
  private static final int WARM_UP_LOOPS = 2_000;
  private static final double LOOP_SECONDS = 0.02;
  private static final int SWITCH_EVERY_LOOPS = 37;
  private static final long ALLOWED_BYTES = 1024;
  private static final double NANOSECONDS_PER_MICROSECOND = 1000.0;

  private static final LedSegment LEFT = new LedSegment("Left", 0, 40);
  private static final LedSegment MIDDLE = new LedSegment("Middle", 40, 40);
  private static final LedSegment RIGHT = new LedSegment("Right", 80, 40);

  private final ManualClock clock = new ManualClock();
  private final RampProgress progress = new RampProgress();
  private final LedStatus leds =
      new LedStatus(
          STRIP_LENGTH,
          List.of(LEFT, MIDDLE, RIGHT),
          new LedState("Idle", 0, new SolidPattern(RgbColor.WHITE)),
          new LedIOSim(STRIP_LENGTH),
          new RecordingLedRecorder(),
          clock);
  private final FeedbackRequest chase =
      leds.request(state("Chase", 10, new ChasePattern(RgbColor.GREEN, RgbColor.OFF, 3, 8, 20)));
  private final FeedbackRequest blink =
      leds.request(state("Blink", 20, new BlinkPattern(RgbColor.RED, RgbColor.OFF, 0.3)), LEFT);
  private final FeedbackRequest breathe =
      leds.request(state("Breathe", 20, new BreathePattern(RgbColor.BLUE, 2.0)), MIDDLE);
  private final FeedbackRequest bar =
      leds.request(
          state("Bar", 20, new ProgressBarPattern(RgbColor.YELLOW, RgbColor.OFF, progress)), RIGHT);

  private static LedState state(String name, int priority, LedPattern pattern) {
    return new LedState(name, priority, pattern);
  }

  @Test
  void tenThousandLoopsAllocateNothing() {
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    long threadId = Thread.currentThread().getId();
    chase.setActive(true);
    runLoops(WARM_UP_LOOPS);

    long bytesBefore = threads.getThreadAllocatedBytes(threadId);
    long nanosBefore = System.nanoTime();
    runLoops(LOOPS);
    long nanosAfter = System.nanoTime();
    long allocatedBytes = threads.getThreadAllocatedBytes(threadId) - bytesBefore;

    double microsPerLoop = (nanosAfter - nanosBefore) / NANOSECONDS_PER_MICROSECOND / LOOPS;
    System.out.printf(
        "LedStatus 120 LEDs x 3 segments: %d bytes over %d loops, %.2f us per loop%n",
        allocatedBytes, LOOPS, microsPerLoop);
    assertTrue(allocatedBytes <= ALLOWED_BYTES, "allocated " + allocatedBytes + " bytes");
  }

  private void runLoops(int count) {
    for (int loop = 0; loop < count; loop++) {
      boolean on = (loop / SWITCH_EVERY_LOOPS) % 2 == 0;
      blink.setActive(on);
      breathe.setActive(!on);
      bar.setActive(true);
      progress.step();
      clock.advanceSeconds(LOOP_SECONDS);
      leds.update();
    }
  }
}
