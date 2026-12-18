package org.team11785.starforge.feedback.rumble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.ManualClock;

class RumbleStatusTest {
  private static final double EPSILON = 1e-9;
  private static final double LOOP_SECONDS = 0.02;

  private ManualClock clock;
  private RecordingRumbleOutput output;
  private RecordingRumbleRecorder recorder;
  private DefaultRumbleStates states;
  private RumbleStatus rumble;
  private FeedbackRequest pieceAcquired;
  private FeedbackRequest aligned;

  @BeforeEach
  void setUp() {
    clock = new ManualClock();
    output = new RecordingRumbleOutput();
    recorder = new RecordingRumbleRecorder();
    states = new DefaultRumbleStates();
    rumble = new RumbleStatus(output, recorder, clock);
    pieceAcquired = rumble.request(states.pieceAcquired());
    aligned = rumble.request(states.aligned());
  }

  @Test
  void nothingRequestedIsSilent() {
    rumble.update();
    assertNull(rumble.shownState());
    assertEquals(0, output.left, EPSILON);
  }

  @Test
  void pieceAcquiredIsADoublePulseThenStopsWhileStillHeld() {
    pieceAcquired.setActive(true);
    int pulsesStarted = countPulsesOver(1.0);
    assertEquals(2, pulsesStarted);
    assertNull(rumble.shownState());
  }

  @Test
  void alignedRumblesSteadilyAndThePulseBeatsIt() {
    aligned.setActive(true);
    rumble.update();
    assertSame(states.aligned(), rumble.shownState());
    assertEquals(0.4, output.right, EPSILON);
    pieceAcquired.setActive(true);
    rumble.update();
    assertSame(states.pieceAcquired(), recorder.lastState);
    assertEquals(1.0, output.left, EPSILON);
  }

  @Test
  void writesTheOutputOnlyWhenTheStrengthChanges() {
    aligned.setActive(true);
    rumble.update();
    rumble.update();
    rumble.update();
    assertEquals(1, output.writes);
  }

  @Test
  void pulseRumbleTiming() {
    PulseRumble pulse = new PulseRumble(1.0, 0.1, 0.1, 2);
    assertEquals(0.3, pulse.totalSeconds(), EPSILON);
    assertEquals(1.0, pulse.strengthAt(0.05), EPSILON);
    assertEquals(0.0, pulse.strengthAt(0.15), EPSILON);
    assertEquals(1.0, pulse.strengthAt(0.25), EPSILON);
    assertEquals(0.0, pulse.strengthAt(0.35), EPSILON);
  }

  private int countPulsesOver(double seconds) {
    int pulses = 0;
    double previous = 0;
    for (double elapsed = 0; elapsed < seconds; elapsed += LOOP_SECONDS) {
      rumble.update();
      if (output.left > 0 && previous == 0) {
        pulses++;
      }
      previous = output.left;
      clock.advanceSeconds(LOOP_SECONDS);
    }
    return pulses;
  }
}
