package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GraphFollowerTest {
  private static final int MAX_LOOPS = 200;
  private static final int FEW_LOOPS = 5;
  private static final int SETTLE_LOOPS = 4;
  private static final double TOLERANCE = 0.011;
  private static final int NOT_REACHED = -1;
  private static final int LOOPS_PAST_TIMEOUT =
      (int) Math.ceil(FakeSuperstructure.TIMEOUT_SECONDS / FakeSuperstructure.LOOP_SECONDS) + 2;

  private final FakeSuperstructure rig = FakeSuperstructure.withoutHoming();

  @Test
  void followsTheShortestPathOneEdgeAtATime() {
    rig.follower.request(rig.intake);
    assertReaches(rig.intake);

    rig.follower.request(rig.score);
    rig.loop();
    assertEquals("Intake>Stow>Score", rig.follower.pathText());
    assertEquals("Stow", rig.follower.nextName());
    assertEquals("Intake->Stow", rig.follower.edgeName());
    assertReaches(rig.score);
    assertEquals(0, rig.unsafeLoops());
  }

  @Test
  void sequencedEdgeMovesThePivotOnlyAfterTheElevatorSettles() {
    rig.follower.request(rig.score);
    for (int i = 0; i < MAX_LOOPS && rig.pivot.goalsSet() == 0; i++) {
      rig.loop();
      assertTrue(rig.follower.edgeElapsedSeconds() < FakeSuperstructure.TIMEOUT_SECONDS);
    }
    assertEquals(rig.score.goal(0), rig.elevator.position(), TOLERANCE);
    assertReaches(rig.score);
  }

  @Test
  void constraintBlocksThePivotUntilTheElevatorIsHighEnough() {
    FakeSuperstructure parallel =
        new FakeSuperstructure(false, FakeSuperstructure.NO_HOMING, OnHomingTimeout.STAY_UNHOMED);
    parallel.follower.request(parallel.score);
    parallel.loop();

    assertEquals(FakeSuperstructure.RULE, parallel.follower.blockedBy());
    assertEquals(0, parallel.pivot.goalsSet());
    assertTrue(parallel.loopUntilAt(parallel.score, MAX_LOOPS) != NOT_REACHED);
    assertEquals("", parallel.follower.blockedBy());
    assertEquals(0, parallel.unsafeLoops());
  }

  @Test
  void constraintKeepsTheElevatorUpUntilThePivotIsStowed() {
    rig.follower.request(rig.score);
    assertReaches(rig.score);
    int elevatorGoals = rig.elevator.goalsSet();

    rig.follower.request(rig.intake);
    rig.loop();
    assertEquals(FakeSuperstructure.RULE, rig.follower.blockedBy());
    assertEquals(elevatorGoals, rig.elevator.goalsSet());
    assertReaches(rig.intake);
    assertEquals(0, rig.unsafeLoops());
  }

  @Test
  void timeoutHoldsWhereItIsAndRaisesTheAlarm() {
    rig.elevator.jam();
    rig.follower.request(rig.high);
    rig.loops(LOOPS_PAST_TIMEOUT);

    assertEquals(FollowerPhase.HOLDING, rig.follower.phase());
    assertTrue(rig.alarms.edgeAlarmUp());
    assertEquals("Superstructure: Stow->High timed out; holding", rig.alarms.edgeText());
    assertEquals("TimedOut", rig.follower.blockedBy());
    assertEquals(rig.elevator.position(), rig.elevator.goal());
    assertEquals("Stow", rig.follower.current().name());
    assertFalse(rig.follower.isAt(rig.high));

    rig.loops(FEW_LOOPS);
    assertEquals(FollowerPhase.HOLDING, rig.follower.phase());
  }

  @Test
  void requestAfterATimeoutRetriesAndClearsTheAlarm() {
    rig.elevator.jam();
    rig.follower.request(rig.high);
    rig.loops(LOOPS_PAST_TIMEOUT);

    rig.elevator.free(FakeSuperstructure.ELEVATOR_SPEED);
    rig.follower.request(rig.high);
    assertReaches(rig.high);
    assertFalse(rig.alarms.edgeAlarmUp());
  }

  @Test
  void newGoalMidEdgeGoesBackWhenThatIsCloser() {
    rig.follower.request(rig.high);
    rig.loops(FEW_LOOPS);
    rig.follower.request(rig.intake);
    rig.loop();

    assertEquals("Stow", rig.follower.current().name());
    assertEquals("Stow", rig.follower.nextName());
    assertEquals("High->Stow", rig.follower.edgeName());
    double highest = rig.elevator.position();
    for (int i = 0; i < MAX_LOOPS && !rig.follower.isAt(rig.intake); i++) {
      rig.loop();
      highest = Math.max(highest, rig.elevator.position());
    }
    assertTrue(highest < rig.high.goal(0) / 2);
  }

  @Test
  void newGoalMidEdgeFinishesTheEdgeOnATie() {
    rig.follower.request(rig.high);
    rig.loops(FEW_LOOPS);
    rig.follower.request(rig.score);
    rig.loop();

    assertEquals("Stow->High", rig.follower.edgeName());
    assertReaches(rig.score);
    assertEquals(0, rig.unsafeLoops());
  }

  @Test
  void disablingMidEdgeHoldsAndEnablingDoesNotResume() {
    rig.follower.request(rig.high);
    rig.loops(FEW_LOOPS);
    rig.enable.setEnabled(false);
    rig.loops(FEW_LOOPS);
    assertEquals(FollowerPhase.HOLDING, rig.follower.phase());

    int elevatorGoals = rig.elevator.goalsSet();
    rig.enable.setEnabled(true);
    rig.loops(FEW_LOOPS);
    assertEquals(FollowerPhase.HOLDING, rig.follower.phase());
    assertEquals(elevatorGoals, rig.elevator.goalsSet());
    assertEquals("Stow", rig.follower.goal().name());

    rig.follower.request(rig.high);
    assertReaches(rig.high);
  }

  @Test
  void requestWhileDisabledIsDroppedOnEnable() {
    rig.enable.setEnabled(false);
    rig.loop();
    rig.follower.request(rig.high);
    rig.loop();
    rig.enable.setEnabled(true);
    rig.loops(FEW_LOOPS);

    assertTrue(rig.follower.isAt(rig.stow));
    assertEquals(0, rig.elevator.goalsSet());
  }

  @Test
  void unreachableGoalSaysNoPathAndStays() {
    rig.follower.request(rig.island);
    rig.loop();

    assertEquals("NoPath", rig.follower.blockedBy());
    assertEquals(FollowerPhase.IDLE, rig.follower.phase());
    assertEquals(0, rig.elevator.goalsSet());
  }

  @Test
  void edgeEndsOnlyAfterTheSettleTime() {
    rig.follower.request(rig.intake);
    int loops = rig.loopUntilAt(rig.intake, MAX_LOOPS);
    int travelLoops =
        (int) Math.ceil(rig.intake.goal(0) / FakeSuperstructure.ELEVATOR_SPEED - TOLERANCE);
    assertTrue(loops >= travelLoops + SETTLE_LOOPS - 1);
  }

  private void assertReaches(SuperstructureState state) {
    assertTrue(rig.loopUntilAt(state, MAX_LOOPS) != NOT_REACHED, "never reached " + state);
  }
}
