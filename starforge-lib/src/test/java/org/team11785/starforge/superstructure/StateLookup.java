package org.team11785.starforge.superstructure;

import org.junit.jupiter.api.function.Executable;

/** Looks a state up in a graph, for assertThrows without a lambda. */
final class StateLookup implements Executable {
  private final StateGraph graph;
  private final SuperstructureState state;

  StateLookup(StateGraph graph, SuperstructureState state) {
    this.graph = graph;
    this.state = state;
  }

  @Override
  public void execute() {
    graph.indexOf(state);
  }
}
