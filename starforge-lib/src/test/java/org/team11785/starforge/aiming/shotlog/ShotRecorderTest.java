package org.team11785.starforge.aiming.shotlog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.aiming.ready.ShotConditions;

class ShotRecorderTest {
  private static final double LOOP_SECONDS = 0.02;
  private static final double CONTACT_TO_SENSOR_SECONDS = 0.06;
  private static final double STEADY = 300.0;
  private static final double DIPPED = 240.0;
  private static final int LONGER_THAN_THE_HISTORY = 200;

  private final ShotsInMemory log = new ShotsInMemory();
  private final ShotRecorder recorder =
      new ShotRecorder(log, CONTACT_TO_SENSOR_SECONDS, LOOP_SECONDS);
  private final ShotConditions conditions = new ShotConditions();

  @Test
  void logsTheSpeedFromBeforeThePieceSlowedTheFlywheel() {
    run(LONGER_THAN_THE_HISTORY, STEADY);
    run(3, DIPPED);
    recorder.fired();

    assertEquals(List.of(STEADY), log.flywheelSpeeds);
  }

  @Test
  void aShotOnTheFirstLoopUsesTheOldestLoopItHas() {
    run(1, DIPPED);
    recorder.fired();

    assertEquals(List.of(DIPPED), log.flywheelSpeeds);
  }

  @Test
  void aShotBeforeAnyLoopIsIgnored() {
    recorder.fired();
    recorder.mark(ShotOutcome.HIT);

    assertEquals(0, recorder.shots());
    assertEquals(List.of(), log.outcomes);
  }

  @Test
  void anOutcomeBelongsToTheNewestShot() {
    run(5, STEADY);
    recorder.fired();
    recorder.mark(ShotOutcome.MISS);
    recorder.fired();
    recorder.mark(ShotOutcome.MISS);
    recorder.mark(ShotOutcome.HIT);

    assertEquals(List.of("1 MISS", "2 MISS", "2 HIT"), log.outcomes);
  }

  @Test
  void aDelayLongerThanTheHistoryIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new ShotRecorder(log, 1.0, LOOP_SECONDS));
  }

  private void run(int loops, double flywheelSpeed) {
    conditions.flywheelRadiansPerSecond = flywheelSpeed;
    for (int i = 0; i < loops; i++) {
      recorder.update(conditions);
    }
  }
}
