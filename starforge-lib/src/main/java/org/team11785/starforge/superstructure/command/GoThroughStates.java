package org.team11785.starforge.superstructure.command;

import org.team11785.starforge.superstructure.Superstructure;
import org.team11785.starforge.superstructure.SuperstructureState;
import org.wpilib.command2.SequentialCommandGroup;

/** Stops at each state in turn, for example intake, then stow, then L2. */
public class GoThroughStates extends SequentialCommandGroup {
  public GoThroughStates(Superstructure superstructure, SuperstructureState... states) {
    for (SuperstructureState state : states) {
      addCommands(new GoToState(superstructure, state));
    }
  }
}
