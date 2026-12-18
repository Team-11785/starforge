package org.team11785.starforge.superstructure;

import org.junit.jupiter.api.function.Executable;

/** Adds a state to a builder, for assertThrows without a lambda. */
final class StateAdding implements Executable {
  private final StateGraphBuilder builder;
  private final SuperstructureState state;

  StateAdding(StateGraphBuilder builder, SuperstructureState state) {
    this.builder = builder;
    this.state = state;
  }

  @Override
  public void execute() {
    builder.state(state);
  }
}
