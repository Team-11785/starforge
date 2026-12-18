package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.superstructure.constraint.KeepOutZone;
import org.team11785.starforge.superstructure.constraint.StowedBelowHeight;
import org.team11785.starforge.superstructure.constraint.ZoneRange;

class SafetyConstraintTest {
  private static final double SAFE_HEIGHT = 0.5;
  private static final double STOWED = 0.2;
  private static final double TOLERANCE = 0.05;
  private static final double OUT = -0.8;
  private static final double LOW = 0.1;
  private static final double HIGH = 1.0;
  private static final double ANY_SPEED = 1.0;

  private final FakeJoint elevator = new FakeJoint("Elevator", LOW, ANY_SPEED, TOLERANCE);
  private final FakeJoint pivot = new FakeJoint("Pivot", STOWED, ANY_SPEED, TOLERANCE);
  private final FakeJoint roller = new FakeJoint("Roller", 0.0, ANY_SPEED, TOLERANCE);
  private final StowedBelowHeight stowedLow =
      new StowedBelowHeight("StowedLow", elevator, SAFE_HEIGHT, pivot, STOWED, TOLERANCE);
  private final KeepOutZone bumper =
      new KeepOutZone(
          "Bumper", elevator, new ZoneRange(0.0, 0.3), pivot, new ZoneRange(-1.5, -0.5));

  @Test
  void pivotMayNotLeaveStowedWhileTheElevatorIsLow() {
    assertTrue(stowedLow.blocks(pivot, OUT));
    assertFalse(stowedLow.blocks(pivot, STOWED + TOLERANCE / 2));
  }

  @Test
  void pivotMayNotLeaveStowedWhileTheElevatorIsHeadingLow() {
    elevator.setGoal(HIGH);
    elevator.step();
    elevator.setGoal(LOW);
    assertTrue(stowedLow.blocks(pivot, OUT));
  }

  @Test
  void pivotMayLeaveStowedOnceTheElevatorIsHighAndStaying() {
    elevator.setGoal(HIGH);
    elevator.step();
    assertFalse(stowedLow.blocks(pivot, OUT));
  }

  @Test
  void elevatorMayNotGoLowWhileThePivotIsOutOrLeaving() {
    pivot.setGoal(OUT);
    assertTrue(stowedLow.blocks(elevator, LOW));
    pivot.step();
    pivot.setGoal(STOWED);
    assertTrue(stowedLow.blocks(elevator, LOW));
    pivot.step();
    assertFalse(stowedLow.blocks(elevator, LOW));
  }

  @Test
  void elevatorMayAlwaysRiseAboveTheHeight() {
    pivot.setGoal(OUT);
    pivot.step();
    assertFalse(stowedLow.blocks(elevator, HIGH));
  }

  @Test
  void otherJointsAreNeverBlocked() {
    pivot.setGoal(OUT);
    pivot.step();
    assertFalse(stowedLow.blocks(roller, HIGH));
    assertFalse(bumper.blocks(roller, HIGH));
  }

  @Test
  void keepOutZoneBlocksAPivotSweepThroughItWhileTheElevatorIsInsideItsRange() {
    assertTrue(bumper.blocks(pivot, OUT));
    assertFalse(bumper.blocks(pivot, -0.4));
  }

  @Test
  void keepOutZoneAllowsThePivotOnceTheElevatorIsAboveIt() {
    elevator.setGoal(HIGH);
    elevator.step();
    assertFalse(bumper.blocks(pivot, OUT));
  }

  @Test
  void keepOutZoneBlocksTheElevatorSweepingDownIntoItWithThePivotInside() {
    elevator.setGoal(HIGH);
    elevator.step();
    pivot.setGoal(OUT);
    pivot.step();
    assertTrue(bumper.blocks(elevator, LOW));
    assertFalse(bumper.blocks(elevator, SAFE_HEIGHT));
  }

  @Test
  void touchingTheZonesEdgeIsAllowed() {
    assertFalse(bumper.blocks(pivot, -0.5));
  }
}
