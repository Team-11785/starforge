package org.team11785.starforge.superstructure;

import java.util.function.BooleanSupplier;

/** Whether the superstructure is at a state, as the {@link BooleanSupplier} a Trigger needs. */
public class AtStateCondition implements BooleanSupplier {
  private final Superstructure superstructure;
  private final SuperstructureState state;

  public AtStateCondition(Superstructure superstructure, SuperstructureState state) {
    this.superstructure = superstructure;
    this.state = state;
  }

  @Override
  public boolean getAsBoolean() {
    return superstructure.isAt(state);
  }
}
