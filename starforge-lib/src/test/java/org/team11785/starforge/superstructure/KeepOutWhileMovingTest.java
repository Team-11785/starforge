package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.superstructure.constraint.KeepOutWhileMoving;

/** The rule on its own, with 6328's cross member numbers: 0.28 m and -10°. */
class KeepOutWhileMovingTest {
  private static final double LOW = 0.025;
  private static final double L1 = 0.48;
  private static final double HIGH = 1.62;
  private static final double LEVEL = 0.0;
  private static final double DOWN = Math.toRadians(-20.0);
  private static final double ON_THE_EDGE = CrossMemberSuperstructure.MAX_DISPENSER_RADIANS;
  private static final double STILL_BELOW = LOW + 0.1;
  private static final int MAX_SETTLE_LOOPS = 200;

  private final CrossMemberSuperstructure rig = new CrossMemberSuperstructure(true);
  private final FakeJoint elevator = rig.elevator;
  private final FakeJoint dispenser = rig.dispenser;
  private final KeepOutWhileMoving rule = rig.rule();

  @Test
  void dispenserMayTiltUpOnceTheElevatorHasSettledAboveTheCrossMembers() {
    settle(elevator, L1);
    assertFalse(rule.blocks(dispenser, LEVEL));
  }

  @Test
  void dispenserMayNotTiltUpWhileTheElevatorMovesAboveTheCrossMembers() {
    settle(elevator, L1);
    elevator.setGoal(HIGH);
    assertTrue(rule.blocks(dispenser, LEVEL));
  }

  @Test
  void dispenserMayNotTiltUpWhileTheElevatorIsHeadingAboveTheCrossMembers() {
    settle(elevator, LOW);
    elevator.setGoal(L1);
    assertTrue(rule.blocks(dispenser, LEVEL));
  }

  @Test
  void dispenserMayTiltWhileTheElevatorMovesBelowTheCrossMembers() {
    settle(elevator, LOW);
    elevator.setGoal(STILL_BELOW);
    assertFalse(rule.blocks(dispenser, LEVEL));
  }

  @Test
  void dispenserMayPointDownOrTouchTheEdgeAnyTime() {
    settle(dispenser, DOWN);
    settle(elevator, L1);
    elevator.setGoal(HIGH);
    assertFalse(rule.blocks(dispenser, ON_THE_EDGE));
  }

  @Test
  void elevatorMayNotStartAboveTheCrossMembersWhileTheDispenserIsUp() {
    settle(elevator, L1);
    settle(dispenser, LEVEL);
    assertTrue(rule.blocks(elevator, HIGH));
    assertTrue(rule.blocks(elevator, LOW));
  }

  @Test
  void elevatorMayNotStartWhileTheDispenserIsStillTiltingDown() {
    settle(elevator, L1);
    settle(dispenser, LEVEL);
    dispenser.setGoal(DOWN);
    assertTrue(rule.blocks(elevator, HIGH));
  }

  @Test
  void elevatorMayMoveOnceTheDispenserIsDown() {
    settle(elevator, L1);
    settle(dispenser, DOWN);
    assertFalse(rule.blocks(elevator, HIGH));
  }

  @Test
  void resendingTheGoalASettledElevatorHoldsIsNotAMove() {
    settle(elevator, L1);
    settle(dispenser, LEVEL);
    assertFalse(rule.blocks(elevator, L1));
  }

  @Test
  void elevatorMayMoveBelowTheCrossMembersWithTheDispenserUp() {
    settle(dispenser, LEVEL);
    assertFalse(rule.blocks(elevator, STILL_BELOW));
  }

  private static void settle(FakeJoint joint, double goal) {
    joint.setGoal(goal);
    for (int i = 0; i < MAX_SETTLE_LOOPS && !joint.atGoal(); i++) {
      joint.step();
    }
    joint.step();
  }
}
