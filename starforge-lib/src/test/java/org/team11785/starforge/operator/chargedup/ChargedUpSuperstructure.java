package org.team11785.starforge.operator.chargedup;

import org.team11785.starforge.superstructure.EdgePlan;
import org.team11785.starforge.superstructure.GraphFollower;
import org.team11785.starforge.superstructure.HomingSequence;
import org.team11785.starforge.superstructure.SafetyConstraint;
import org.team11785.starforge.superstructure.StateGraph;
import org.team11785.starforge.superstructure.StateGraphBuilder;
import org.team11785.starforge.superstructure.SuperstructureState;
import org.team11785.starforge.superstructure.TransitionTiming;

/**
 * An example 2023 arm: an elevator and a wrist with a state for every kind of node, all reached
 * from Stow. The numbers are made up; only the state names matter to the grid.
 */
final class ChargedUpSuperstructure {
  static final double LOOP_SECONDS = 0.02;

  private static final double ELEVATOR_STEP = 0.03;
  private static final double WRIST_STEP = 0.08;
  private static final double TOLERANCE = 0.01;
  private static final TransitionTiming TIMING = new TransitionTiming(0.04, 3.0);

  final StepJoint elevator = new StepJoint("Elevator", 0.0, ELEVATOR_STEP, TOLERANCE);
  final StepJoint wrist = new StepJoint("Wrist", 0.0, WRIST_STEP, TOLERANCE);
  final SuperstructureState stow = new SuperstructureState("Stow", 0.0, 0.0);
  final StateGraph graph;
  final GraphFollower follower;
  private double nowSeconds = 0.0;

  ChargedUpSuperstructure() {
    StateGraphBuilder builder = new StateGraphBuilder(elevator, wrist).state(stow);
    addScoring(builder, ChargedUpGrid.HYBRID_STATE, 0.1, 0.9);
    addScoring(builder, ChargedUpGrid.CONE_MID_STATE, 0.7, 0.6);
    addScoring(builder, ChargedUpGrid.CONE_HIGH_STATE, 1.2, 0.5);
    addScoring(builder, ChargedUpGrid.CUBE_MID_STATE, 0.6, 0.8);
    addScoring(builder, ChargedUpGrid.CUBE_HIGH_STATE, 1.0, 0.7);
    graph = builder.build();
    QuietSuperstructure quiet = new QuietSuperstructure();
    follower =
        new GraphFollower(
            graph, stow, new SafetyConstraint[0], TIMING, HomingSequence.none(quiet), quiet, quiet);
  }

  void loop() {
    elevator.step();
    wrist.step();
    nowSeconds += LOOP_SECONDS;
    follower.update(nowSeconds);
  }

  private void addScoring(StateGraphBuilder builder, String name, double height, double angle) {
    SuperstructureState state = new SuperstructureState(name, height, angle);
    builder.state(state).twoWay(stow, state, EdgePlan.first(elevator).then(wrist));
  }
}
