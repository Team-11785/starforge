package org.team11785.starforge.superstructure.command;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import org.team11785.starforge.superstructure.Superstructure;
import org.team11785.starforge.superstructure.SuperstructureState;

/**
 * Goes to a scoring state, runs the scoring action there (for example an eject), then goes to the
 * state to leave in. The action must not require the superstructure.
 */
public class ScoreAtState extends SequentialCommandGroup {
  public ScoreAtState(
      Superstructure superstructure,
      SuperstructureState scoreState,
      Command action,
      SuperstructureState leaveState) {
    addCommands(
        new GoToState(superstructure, scoreState),
        action,
        new GoToState(superstructure, leaveState));
  }
}
