package org.team11785.starforge.operator;

import org.team11785.starforge.field.AllianceSource;
import org.team11785.starforge.field.FieldSymmetry;
import org.team11785.starforge.superstructure.SuperstructureState;

/**
 * The operator selection with everything built on it: the drive goal, the superstructure state and
 * the filled targets. One object to hand to the commands instead of four.
 */
public class OperatorTargeting {
  private final OperatorSelection selection;
  private final SelectedTargetGoal goal;
  private final SelectedState state;
  private final FilledTargets filled;

  /**
   * @param fallback the state to go to when nothing is selected, usually stow
   */
  public OperatorTargeting(
      OperatorSelection selection,
      FieldSymmetry symmetry,
      AllianceSource alliance,
      StatesByName states,
      SuperstructureState fallback) {
    this.selection = selection;
    goal = new SelectedTargetGoal(selection, symmetry, alliance);
    state = new SelectedState(selection, states, fallback);
    filled = new FilledTargets(selection.grid());
  }

  public OperatorSelection selection() {
    return selection;
  }

  public SelectedTargetGoal goal() {
    return goal;
  }

  public SelectedState state() {
    return state;
  }

  public FilledTargets filled() {
    return filled;
  }
}
