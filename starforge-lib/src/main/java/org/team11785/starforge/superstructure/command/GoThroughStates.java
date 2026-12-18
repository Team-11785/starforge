package org.team11785.starforge.superstructure.command;

import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import org.team11785.starforge.superstructure.Superstructure;
import org.team11785.starforge.superstructure.SuperstructureState;

/** Stops at each state in turn, for example intake, then stow, then L2. */
public class GoThroughStates extends SequentialCommandGroup {
  public GoThroughStates(Superstructure superstructure, SuperstructureState... states) {
    for (SuperstructureState state : states) {
      addCommands(new GoToState(superstructure, state));
    }
  }
}
