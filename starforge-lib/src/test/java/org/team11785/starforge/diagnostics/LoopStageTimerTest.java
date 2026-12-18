package org.team11785.starforge.diagnostics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoopStageTimerTest {
  private static final double EPSILON = 1e-9;
  private static final long TWO_MS_IN_MICROSECONDS = 2000;
  private static final long THREE_MS_IN_MICROSECONDS = 3000;

  private FakeClock clock;
  private LastDurationRecorder recorder;
  private LoopStageTimer timer;

  @BeforeEach
  void setUp() {
    clock = new FakeClock();
    recorder = new LastDurationRecorder();
    timer = new LoopStageTimer(clock, recorder, TestStage.TOTAL);
  }

  @Test
  void eachStageMeasuresTimeSincePreviousStage() {
    timer.startLoop();
    clock.advance(TWO_MS_IN_MICROSECONDS);
    assertEquals(2.0, timer.endStage(TestStage.HARDWARE_REFRESH), EPSILON);
    clock.advance(THREE_MS_IN_MICROSECONDS);
    assertEquals(3.0, timer.endStage(TestStage.COMMANDS), EPSILON);
  }

  @Test
  void totalCoversTheWholeLoop() {
    timer.startLoop();
    clock.advance(TWO_MS_IN_MICROSECONDS);
    timer.endStage(TestStage.HARDWARE_REFRESH);
    clock.advance(THREE_MS_IN_MICROSECONDS);
    timer.endStage(TestStage.COMMANDS);
    assertEquals(5.0, timer.endLoop(), EPSILON);
  }

  @Test
  void eachStageIsRecordedUnderItsOwnStage() {
    timer.startLoop();
    clock.advance(TWO_MS_IN_MICROSECONDS);
    timer.endStage(TestStage.COMMANDS);
    assertEquals(TestStage.COMMANDS, recorder.lastStage);
    assertEquals(2.0, recorder.lastDurationMilliseconds, EPSILON);
  }

  @Test
  void endLoopIsRecordedUnderTheTotalStage() {
    timer.startLoop();
    clock.advance(THREE_MS_IN_MICROSECONDS);
    timer.endLoop();
    assertEquals(TestStage.TOTAL, recorder.lastStage);
    assertEquals(3.0, recorder.lastDurationMilliseconds, EPSILON);
  }
}
