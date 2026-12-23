package org.team11785.starforge.operator.command;

import org.team11785.starforge.operator.FilledTargets;
import org.team11785.starforge.operator.OperatorSelection;
import org.wpilib.command2.Command;

/** Marks the selected target filled, so the app greys it out. Ends at once; requires nothing. */
public class MarkSelectedFilled extends Command {
  private final OperatorSelection selection;
  private final FilledTargets filled;

  public MarkSelectedFilled(OperatorSelection selection, FilledTargets filled) {
    this.selection = selection;
    this.filled = filled;
  }

  @Override
  public void initialize() {
    if (selection.hasTarget()) {
      filled.markFilled(selection.targetIndex());
    }
  }

  @Override
  public boolean isFinished() {
    return true;
  }

  @Override
  public boolean runsWhenDisabled() {
    return true;
  }
}
