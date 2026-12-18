package org.team11785.starforge.superstructure;

import org.team11785.starforge.superstructure.constraint.KeepOutWhileMoving;
import org.team11785.starforge.superstructure.constraint.ZoneRange;

/**
 * Manta's real hazard with 6328's numbers: while the carriage travels above 0.28 m the dispenser
 * must point at or below -10°, or it hits the elevator's cross members; standing still it may tilt
 * up, so L1 scores at 0° with the elevator at 0.48 m. Each loop counts the loops where the elevator
 * moved above the cross members with the dispenser tilted up.
 */
final class CrossMemberSuperstructure {
  static final String RULE = "CrossMember";
  static final double DANGER_ABOVE_METERS = 0.28;
  static final double MAX_DISPENSER_RADIANS = Math.toRadians(-10.0);
  static final double L1_METERS = 0.48;
  static final double L1_RADIANS = 0.0;
  static final double DISPENSER_TOLERANCE = Math.toRadians(1.0);
  static final int NOT_REACHED = -1;

  private static final double LOOP_SECONDS = 0.02;
  private static final double SETTLE_SECONDS = 0.04;
  private static final double EDGE_TIMEOUT_SECONDS = 3.0;
  private static final double ELEVATOR_SPEED_PER_LOOP = 0.04;
  private static final double DISPENSER_SPEED_PER_LOOP = Math.toRadians(4.0);
  private static final double ELEVATOR_TOLERANCE = 0.01;
  private static final double MAX_TRAVEL_METERS = 1.83;
  private static final double MAX_DISPENSER_TRAVEL_RADIANS = Math.toRadians(90.0);
  private static final double STOW_METERS = 0.025;
  private static final double STOW_RADIANS = Math.toRadians(10.5);
  private static final double LIFT_RADIANS = MAX_DISPENSER_RADIANS - 2 * DISPENSER_TOLERANCE;

  final FakeJoint elevator =
      new FakeJoint("Elevator", STOW_METERS, ELEVATOR_SPEED_PER_LOOP, ELEVATOR_TOLERANCE);
  final FakeJoint dispenser =
      new FakeJoint("Dispenser", STOW_RADIANS, DISPENSER_SPEED_PER_LOOP, DISPENSER_TOLERANCE);

  final SuperstructureState stow = state("Stow", STOW_METERS, STOW_RADIANS);
  final SuperstructureState l1Lift = state("L1Lift", L1_METERS, LIFT_RADIANS);
  final SuperstructureState l1 = state("L1", L1_METERS, L1_RADIANS);
  final SuperstructureState l2 = state("L2", 0.55, Math.toRadians(-35.0));
  final SuperstructureState l3 = state("L3", 0.95, Math.toRadians(-35.0));
  final SuperstructureState l4 = state("L4", 1.62, Math.toRadians(-48.0));
  final SuperstructureState algaeStow = state("AlgaeStow", 0.1, Math.toRadians(-40.0));
  final SuperstructureState algaeLow = state("AlgaeLow", 0.65, Math.toRadians(-55.0));
  final SuperstructureState algaeHigh = state("AlgaeHigh", 1.0, Math.toRadians(-55.0));
  final SuperstructureState[] all = {stow, l1Lift, l1, l2, l3, l4, algaeStow, algaeLow, algaeHigh};

  final FakeEnableState enable = new FakeEnableState();
  final RecordingAlarms alarms = new RecordingAlarms();
  final GraphFollower follower;
  private double nowSeconds = 0.0;
  private int unsafeLoops = 0;

  /**
   * @param liftBeforeTilting whether L1 is reached through L1Lift (dispenser down, elevator up,
   *     then tilt), or straight from Stow with the dispenser tilted first, a plan the rule must
   *     stop
   */
  CrossMemberSuperstructure(boolean liftBeforeTilting) {
    follower =
        new GraphFollower(
            graph(liftBeforeTilting),
            stow,
            new SafetyConstraint[] {rule()},
            new TransitionTiming(SETTLE_SECONDS, EDGE_TIMEOUT_SECONDS),
            HomingSequence.none(alarms),
            enable,
            alarms);
  }

  KeepOutWhileMoving rule() {
    return new KeepOutWhileMoving(
        RULE,
        elevator,
        new ZoneRange(DANGER_ABOVE_METERS, MAX_TRAVEL_METERS),
        dispenser,
        new ZoneRange(MAX_DISPENSER_RADIANS, MAX_DISPENSER_TRAVEL_RADIANS));
  }

  void loop() {
    double elevatorBefore = elevator.position();
    elevator.step();
    dispenser.step();
    nowSeconds += LOOP_SECONDS;
    follower.update(nowSeconds);
    countUnsafe(elevatorBefore);
  }

  void loops(int count) {
    for (int i = 0; i < count; i++) {
      loop();
    }
  }

  /** Loops until the follower is at the state; returns how many loops it took, or -1. */
  int loopUntilAt(SuperstructureState state, int maxLoops) {
    for (int i = 1; i <= maxLoops; i++) {
      loop();
      if (follower.isAt(state)) {
        return i;
      }
    }
    return NOT_REACHED;
  }

  int unsafeLoops() {
    return unsafeLoops;
  }

  private StateGraph graph(boolean liftBeforeTilting) {
    EdgePlan dispenserDownFirst = EdgePlan.first(dispenser).then(elevator);
    EdgePlan together = EdgePlan.parallel();
    StateGraphBuilder builder =
        new StateGraphBuilder(elevator, dispenser)
            .state(stow)
            .state(l1Lift)
            .state(l1)
            .state(l2)
            .state(l3)
            .state(l4)
            .state(algaeStow)
            .state(algaeLow)
            .state(algaeHigh)
            .twoWay(stow, l2, dispenserDownFirst)
            .twoWay(stow, l3, dispenserDownFirst)
            .twoWay(stow, l4, dispenserDownFirst)
            .twoWay(l2, l3, together)
            .twoWay(l3, l4, together)
            .twoWay(stow, algaeStow, dispenserDownFirst)
            .twoWay(algaeStow, algaeLow, together)
            .twoWay(algaeLow, algaeHigh, together);
    if (liftBeforeTilting) {
      return builder.twoWay(stow, l1Lift, dispenserDownFirst).twoWay(l1Lift, l1, together).build();
    }
    return builder.twoWay(stow, l1, dispenserDownFirst).build();
  }

  private void countUnsafe(double elevatorBefore) {
    boolean elevatorMoving = elevator.position() != elevatorBefore;
    boolean aboveCrossMembers = elevator.position() > DANGER_ABOVE_METERS;
    boolean tiltedUp = dispenser.position() > MAX_DISPENSER_RADIANS;
    if (elevatorMoving && aboveCrossMembers && tiltedUp) {
      unsafeLoops++;
    }
  }

  private static SuperstructureState state(
      String name, double heightMeters, double dispenserRadians) {
    return new SuperstructureState(name, heightMeters, dispenserRadians);
  }
}
