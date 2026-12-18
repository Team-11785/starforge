package org.team11785.starforge.superstructure;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects the joints, states and allowed transitions of a superstructure, then builds the {@link
 * StateGraph}. Every state needs one goal per joint, in the order the joints are given here.
 */
public class StateGraphBuilder {
  private final SuperstructureJoint[] joints;
  private final List<SuperstructureState> states = new ArrayList<>();
  private final List<PendingEdge> edges = new ArrayList<>();

  public StateGraphBuilder(SuperstructureJoint... joints) {
    this.joints = joints.clone();
  }

  public StateGraphBuilder state(SuperstructureState state) {
    requireGoalPerJoint(state);
    requireNewName(state);
    states.add(state);
    return this;
  }

  /** Allows going from one state to another, moving joints in the plan's order. */
  public StateGraphBuilder edge(SuperstructureState from, SuperstructureState to, EdgePlan plan) {
    edges.add(new PendingEdge(from, to, plan));
    return this;
  }

  /** Allows both directions; the way back uses the plan's steps reversed. */
  public StateGraphBuilder twoWay(SuperstructureState a, SuperstructureState b, EdgePlan plan) {
    edge(a, b, plan);
    return edge(b, a, plan.reversed());
  }

  public StateGraph build() {
    Edge[][] edgeBetween = new Edge[states.size()][states.size()];
    for (PendingEdge pending : edges) {
      Edge edge = resolve(pending);
      edgeBetween[edge.from()][edge.to()] = edge;
    }
    return new StateGraph(joints, states.toArray(new SuperstructureState[0]), edgeBetween);
  }

  private Edge resolve(PendingEdge pending) {
    int from = indexOf(pending.from());
    int to = indexOf(pending.to());
    if (from == to) {
      throw new IllegalArgumentException(pending.from().name() + " has an edge to itself");
    }
    return new Edge(
        from, to, pending.plan().resolve(joints), pending.from().name(), pending.to().name());
  }

  private int indexOf(SuperstructureState state) {
    int index = states.indexOf(state);
    if (index < 0) {
      throw new IllegalArgumentException(state.name() + " was not added with state()");
    }
    return index;
  }

  private void requireGoalPerJoint(SuperstructureState state) {
    if (state.goalCount() != joints.length) {
      throw new IllegalArgumentException(
          state.name() + " has " + state.goalCount() + " goals for " + joints.length + " joints");
    }
  }

  private void requireNewName(SuperstructureState state) {
    for (SuperstructureState existing : states) {
      if (existing.name().equals(state.name())) {
        throw new IllegalArgumentException("two states are named " + state.name());
      }
    }
  }
}
