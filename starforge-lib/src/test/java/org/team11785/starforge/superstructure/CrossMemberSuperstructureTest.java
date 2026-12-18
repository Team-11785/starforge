package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Manta's cross member rule, 6328's numbers, through the whole follower. */
class CrossMemberSuperstructureTest {
  private static final int MAX_LOOPS = 400;
  private static final int LOOPS_PAST_TIMEOUT = 200;
  private static final double METERS_TOLERANCE = 0.01;

  @Test
  void l1ScoresWithTheDispenserLevelAtL1Height() {
    CrossMemberSuperstructure rig = new CrossMemberSuperstructure(true);
    rig.follower.request(rig.l1);
    assertNotEquals(CrossMemberSuperstructure.NOT_REACHED, rig.loopUntilAt(rig.l1, MAX_LOOPS));

    assertEquals(CrossMemberSuperstructure.L1_METERS, rig.elevator.position(), METERS_TOLERANCE);
    assertEquals(
        CrossMemberSuperstructure.L1_RADIANS,
        rig.dispenser.position(),
        CrossMemberSuperstructure.DISPENSER_TOLERANCE);
    assertEquals(0, rig.unsafeLoops());
  }

  @Test
  void tourOfEveryPairOfStatesNeverMovesTheElevatorWithTheDispenserUp() {
    CrossMemberSuperstructure rig = new CrossMemberSuperstructure(true);
    for (SuperstructureState from : rig.all) {
      for (SuperstructureState to : rig.all) {
        goTo(rig, from);
        goTo(rig, to);
      }
    }
    assertEquals(0, rig.unsafeLoops());
    assertFalse(rig.alarms.edgeAlarmUp());
  }

  @Test
  void leavingL1TiltsTheDispenserDownBeforeTheElevatorMoves() {
    CrossMemberSuperstructure rig = new CrossMemberSuperstructure(true);
    goTo(rig, rig.l1);
    rig.follower.request(rig.l4);
    rig.loop();

    assertEquals("L1->L1Lift", rig.follower.edgeName());
    assertEquals("L1>L1Lift>Stow>L4", rig.follower.pathText());
    goTo(rig, rig.l4);
    assertEquals(0, rig.unsafeLoops());
  }

  @Test
  void aPlanThatTiltsBeforeLiftingIsBlockedAndHoldsSafely() {
    CrossMemberSuperstructure rig = new CrossMemberSuperstructure(false);
    rig.follower.request(rig.l1);
    rig.loops(LOOPS_PAST_TIMEOUT);

    assertTrue(rig.elevator.position() < CrossMemberSuperstructure.DANGER_ABOVE_METERS);
    assertEquals(FollowerPhase.HOLDING, rig.follower.phase());
    assertTrue(rig.alarms.edgeAlarmUp());
    assertEquals(0, rig.unsafeLoops());
  }

  @Test
  void theBlockedPlanNamesTheRule() {
    CrossMemberSuperstructure rig = new CrossMemberSuperstructure(false);
    rig.follower.request(rig.l1);
    for (int i = 0; i < MAX_LOOPS && rig.follower.blockedBy().isEmpty(); i++) {
      rig.loop();
    }
    assertEquals(CrossMemberSuperstructure.RULE, rig.follower.blockedBy());
  }

  private static void goTo(CrossMemberSuperstructure rig, SuperstructureState state) {
    rig.follower.request(state);
    assertNotEquals(
        CrossMemberSuperstructure.NOT_REACHED, rig.loopUntilAt(state, MAX_LOOPS), state.name());
  }
}
