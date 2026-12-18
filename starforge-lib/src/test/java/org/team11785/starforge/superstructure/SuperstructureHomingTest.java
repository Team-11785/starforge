package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SuperstructureHomingTest {
  private static final int LOOPS_TO_STOP = 10;
  private static final int MAX_LOOPS = 300;
  private static final int FEW_LOOPS = 3;
  private static final int NOT_REACHED = -1;
  private static final double AT_STOW = 0.011;
  private static final int LOOPS_PAST_TIMEOUT =
      (int) Math.ceil(FakeSuperstructure.HOMING_TIMEOUT_SECONDS / FakeSuperstructure.LOOP_SECONDS)
          + 2;

  @Test
  void firstEnableHomesBeforeTheAutosFirstMove() {
    FakeSuperstructure rig = homingRig(LOOPS_TO_STOP, OnHomingTimeout.STAY_UNHOMED);
    rig.follower.request(rig.high);
    rig.loop();

    assertEquals(FollowerPhase.HOMING, rig.follower.phase());
    assertEquals("Homing:Elevator", rig.follower.blockedBy());
    for (int i = 0; i < MAX_LOOPS && rig.homingTarget.isDriving(); i++) {
      assertEquals(0, rig.elevator.goalsSet());
      assertFalse(rig.follower.isAt(rig.high));
      rig.loop();
    }
    assertEquals(1, rig.homingTarget.zeroings());
    assertTrue(rig.loopUntilAt(rig.high, MAX_LOOPS) != NOT_REACHED);
    assertTrue(rig.follower.isHomed());
  }

  @Test
  void homingTimeoutRaisesTheAlarmAndCanTrustTheBootPosition() {
    FakeSuperstructure rig = homingRig(FakeHomingTarget.NEVER, OnHomingTimeout.TRUST_BOOT_POSITION);
    rig.follower.request(rig.high);
    rig.loops(LOOPS_PAST_TIMEOUT);

    assertTrue(rig.alarms.homingAlarmUp());
    assertEquals("Superstructure: Elevator homing timed out after 1.0 s", rig.alarms.homingText());
    assertFalse(rig.homingTarget.isDriving());
    assertTrue(rig.loopUntilAt(rig.high, MAX_LOOPS) != NOT_REACHED);
  }

  @Test
  void homingTimeoutCanBlockEveryTransitionUntilARehome() {
    FakeSuperstructure rig = homingRig(FakeHomingTarget.NEVER, OnHomingTimeout.STAY_UNHOMED);
    rig.follower.request(rig.high);
    rig.loops(2 * LOOPS_PAST_TIMEOUT);

    assertEquals(1, rig.homingTarget.homingRuns());
    assertEquals("Homing:Elevator", rig.follower.blockedBy());
    assertEquals(0, rig.elevator.goalsSet());

    rig.homingTarget.reachStopAfter(LOOPS_TO_STOP);
    rig.follower.requestRehome();
    assertTrue(rig.loopUntilAt(rig.high, MAX_LOOPS) != NOT_REACHED);
    assertEquals(2, rig.homingTarget.homingRuns());
    assertFalse(rig.alarms.homingAlarmUp());
  }

  @Test
  void rehomeTravelsHomeFirstThenReturnsToTheGoal() {
    FakeSuperstructure rig = homingRig(LOOPS_TO_STOP, OnHomingTimeout.STAY_UNHOMED);
    rig.follower.request(rig.high);
    assertTrue(rig.loopUntilAt(rig.high, MAX_LOOPS) != NOT_REACHED);

    rig.follower.requestRehome();
    assertFalse(rig.follower.isHomed());
    for (int i = 0; i < MAX_LOOPS && !rig.homingTarget.isDriving(); i++) {
      rig.loop();
    }
    assertEquals(0.0, rig.elevator.position(), AT_STOW);
    assertEquals("Stow", rig.follower.current().name());
    assertTrue(rig.loopUntilAt(rig.high, MAX_LOOPS) != NOT_REACHED);
    assertEquals(2, rig.homingTarget.zeroings());
  }

  @Test
  void disablingWhileHomingStopsAndHomesAgainOnTheNextEnable() {
    FakeSuperstructure rig = homingRig(LOOPS_TO_STOP, OnHomingTimeout.STAY_UNHOMED);
    rig.loops(FEW_LOOPS);
    rig.enable.setEnabled(false);
    rig.loop();

    assertFalse(rig.homingTarget.isDriving());
    assertEquals(FollowerPhase.IDLE, rig.follower.phase());
    rig.enable.setEnabled(true);
    rig.loop();
    assertEquals(2, rig.homingTarget.homingRuns());
    assertEquals(FollowerPhase.HOMING, rig.follower.phase());
  }

  private static FakeSuperstructure homingRig(int loopsToStop, OnHomingTimeout onTimeout) {
    return new FakeSuperstructure(true, loopsToStop, onTimeout);
  }
}
