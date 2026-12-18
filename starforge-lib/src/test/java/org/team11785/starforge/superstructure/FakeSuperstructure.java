package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.homing.HomingSettings;
import org.team11785.starforge.superstructure.constraint.StowedBelowHeight;

/**
 * An elevator and a pivot as fake joints, with a small graph: Stow, Intake, High and Score, plus
 * Island with no edges. Stow to Score and Score to Intake are one-way. The pivot must be stowed
 * below {@link #SAFE_HEIGHT}. Each loop checks that rule against the joints' real positions and
 * counts the loops that broke it.
 */
final class FakeSuperstructure {
  static final double LOOP_SECONDS = 0.02;
  static final int NOT_REACHED = -1;
  static final double SAFE_HEIGHT = 0.5;
  static final double STOWED = 0.2;
  static final double STOWED_TOLERANCE = 0.05;
  static final double SETTLE_SECONDS = 0.06;
  static final double TIMEOUT_SECONDS = 2.0;
  static final double HOMING_TIMEOUT_SECONDS = 1.0;
  static final int NO_HOMING = -1;
  static final String RULE = "PivotStowedLow";
  static final double ELEVATOR_SPEED = 0.05;

  private static final double PIVOT_SPEED = 0.1;
  private static final double ELEVATOR_TOLERANCE = 0.01;
  private static final double PIVOT_TOLERANCE = 0.02;
  private static final double HOMING_VOLTS = -1.0;
  private static final double STALL_AMPS = 20.0;
  private static final double STALL_SPEED = 0.01;
  private static final int STALL_LOOPS = 3;
  private static final double STOP_POSITION = 0.0;

  final FakeJoint elevator = new FakeJoint("Elevator", 0.0, ELEVATOR_SPEED, ELEVATOR_TOLERANCE);
  final FakeJoint pivot = new FakeJoint("Pivot", STOWED, PIVOT_SPEED, PIVOT_TOLERANCE);
  final SuperstructureState stow = new SuperstructureState("Stow", 0.0, STOWED);
  final SuperstructureState intake = new SuperstructureState("Intake", 0.3, STOWED);
  final SuperstructureState high = new SuperstructureState("High", 1.0, STOWED);
  final SuperstructureState score = new SuperstructureState("Score", 1.0, -0.8);
  final SuperstructureState island = new SuperstructureState("Island", 0.5, STOWED);
  final FakeEnableState enable = new FakeEnableState();
  final RecordingAlarms alarms = new RecordingAlarms();
  final FakeHomingTarget homingTarget;
  final StateGraph graph;
  final GraphFollower follower;
  private double nowSeconds = 0.0;
  private int unsafeLoops = 0;

  /**
   * @param elevatorThenPivot whether Stow to Score moves the elevator first, or both at once
   */
  FakeSuperstructure(boolean elevatorThenPivot, int loopsToStop, OnHomingTimeout onTimeout) {
    homingTarget = new FakeHomingTarget(loopsToStop);
    EdgePlan stowToScore =
        elevatorThenPivot ? EdgePlan.first(elevator).then(pivot) : EdgePlan.parallel();
    graph =
        new StateGraphBuilder(elevator, pivot)
            .state(stow)
            .state(intake)
            .state(high)
            .state(score)
            .state(island)
            .twoWay(stow, intake, EdgePlan.parallel())
            .twoWay(stow, high, EdgePlan.parallel())
            .twoWay(high, score, EdgePlan.parallel())
            .edge(stow, score, stowToScore)
            .edge(score, intake, EdgePlan.parallel())
            .build();
    follower =
        new GraphFollower(
            graph,
            stow,
            new SafetyConstraint[] {
              new StowedBelowHeight(RULE, elevator, SAFE_HEIGHT, pivot, STOWED, STOWED_TOLERANCE)
            },
            new TransitionTiming(SETTLE_SECONDS, TIMEOUT_SECONDS),
            homing(loopsToStop, onTimeout),
            enable,
            alarms);
  }

  static FakeSuperstructure withoutHoming() {
    return new FakeSuperstructure(true, NO_HOMING, OnHomingTimeout.STAY_UNHOMED);
  }

  void loop() {
    elevator.step();
    pivot.step();
    homingTarget.step();
    nowSeconds += LOOP_SECONDS;
    follower.update(nowSeconds);
    countUnsafe();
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

  private HomingSequence homing(int loopsToStop, OnHomingTimeout onTimeout) {
    if (loopsToStop == NO_HOMING) {
      return HomingSequence.none(alarms);
    }
    return new HomingSequence(
        alarms,
        new MechanismHoming(
            "Elevator",
            homingTarget,
            new HomingSettings(HOMING_VOLTS, STALL_AMPS, STALL_SPEED, STALL_LOOPS, STOP_POSITION),
            HOMING_TIMEOUT_SECONDS,
            onTimeout));
  }

  private void countUnsafe() {
    boolean low = elevator.position() < SAFE_HEIGHT;
    boolean pivotOut = Math.abs(pivot.position() - STOWED) > STOWED_TOLERANCE;
    if (low && pivotOut) {
      unsafeLoops++;
    }
  }
}
