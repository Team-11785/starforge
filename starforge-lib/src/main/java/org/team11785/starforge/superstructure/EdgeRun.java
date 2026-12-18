package org.team11785.starforge.superstructure;

import java.util.Arrays;

/**
 * Drives the joints along one edge, step by step. A joint is sent to its goal only when no safety
 * constraint blocks it; a step is done when all its joints have been at their goals for the settle
 * time; the edge times out if it takes longer than the timeout. Allocates nothing per loop.
 */
final class EdgeRun {
  private static final String NOT_BLOCKED = "";
  private static final int FIRST_STEP = 0;

  private final StateGraph graph;
  private final SafetyConstraint[] constraints;
  private final TransitionTiming timing;
  private final boolean[] commanded;
  private Edge edge;
  private int stepIndex;
  private double startSeconds;
  private double settledSinceSeconds = Double.NaN;
  private String blockedBy = NOT_BLOCKED;

  EdgeRun(StateGraph graph, SafetyConstraint[] constraints, TransitionTiming timing) {
    this.graph = graph;
    this.constraints = constraints.clone();
    this.timing = timing;
    commanded = new boolean[graph.jointCount()];
  }

  void start(Edge newEdge, double nowSeconds) {
    edge = newEdge;
    startSeconds = nowSeconds;
    blockedBy = NOT_BLOCKED;
    startStep(FIRST_STEP);
  }

  EdgeProgress update(double nowSeconds) {
    if (elapsedSeconds(nowSeconds) > timing.timeoutSeconds()) {
      return EdgeProgress.TIMED_OUT;
    }
    blockedBy = NOT_BLOCKED;
    commandUnblockedJoints();
    if (stepSettled(nowSeconds)) {
      startStep(stepIndex + 1);
    }
    return progress();
  }

  /** Stops every joint this step has sent somewhere, where it is now. */
  void holdInPlace() {
    int[] joints = edge.step(stepIndex);
    for (int joint : joints) {
      if (commanded[joint]) {
        graph.joint(joint).hold();
      }
    }
  }

  Edge edge() {
    return edge;
  }

  double elapsedSeconds(double nowSeconds) {
    return nowSeconds - startSeconds;
  }

  String blockedBy() {
    return blockedBy;
  }

  private EdgeProgress progress() {
    if (stepIndex >= edge.stepCount()) {
      return EdgeProgress.DONE;
    }
    return blockedBy.isEmpty() ? EdgeProgress.RUNNING : EdgeProgress.BLOCKED;
  }

  private void startStep(int index) {
    stepIndex = index;
    settledSinceSeconds = Double.NaN;
    Arrays.fill(commanded, false);
  }

  private void commandUnblockedJoints() {
    if (stepIndex >= edge.stepCount()) {
      return;
    }
    for (int joint : edge.step(stepIndex)) {
      if (!commanded[joint]) {
        commandUnlessBlocked(joint);
      }
    }
  }

  private void commandUnlessBlocked(int joint) {
    SuperstructureJoint moving = graph.joint(joint);
    double goal = graph.state(edge.to()).goal(joint);
    for (SafetyConstraint constraint : constraints) {
      if (constraint.blocks(moving, goal)) {
        blockedBy = constraint.name();
        return;
      }
    }
    moving.setGoal(goal);
    commanded[joint] = true;
  }

  private boolean stepSettled(double nowSeconds) {
    if (stepIndex >= edge.stepCount() || !stepAtGoal()) {
      settledSinceSeconds = Double.NaN;
      return false;
    }
    if (Double.isNaN(settledSinceSeconds)) {
      settledSinceSeconds = nowSeconds;
    }
    return nowSeconds - settledSinceSeconds >= timing.settleSeconds();
  }

  private boolean stepAtGoal() {
    for (int joint : edge.step(stepIndex)) {
      if (!commanded[joint] || !graph.joint(joint).atGoal()) {
        return false;
      }
    }
    return true;
  }
}
