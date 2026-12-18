package org.team11785.starforge.superstructure;

import org.junit.jupiter.api.function.Executable;

/** Builds a graph, for assertThrows without a lambda. */
final class GraphBuilding implements Executable {
  private final StateGraphBuilder builder;

  GraphBuilding(StateGraphBuilder builder) {
    this.builder = builder;
  }

  @Override
  public void execute() {
    builder.build();
  }
}
