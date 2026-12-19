package org.team11785.starforge.operator;

import org.team11785.starforge.superstructure.SuperstructureState;

/**
 * The superstructure state for the selected target, or a fallback (usually the stow state) when
 * nothing is selected. Commands ask it when they start, so the choice at that moment is used.
 */
public class SelectedState {
  private final OperatorSelection selection;
  private final StatesByName states;
  private final SuperstructureState fallback;

  public SelectedState(
      OperatorSelection selection, StatesByName states, SuperstructureState fallback) {
    this.selection = selection;
    this.states = states;
    this.fallback = fallback;
    states.requireEveryTargetState(selection.grid());
  }

  public SuperstructureState state() {
    if (!selection.hasTarget()) {
      return fallback;
    }
    return states.state(selection.target().stateName());
  }
}
