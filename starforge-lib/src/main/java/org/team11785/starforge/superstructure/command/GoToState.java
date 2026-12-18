package org.team11785.starforge.superstructure.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.superstructure.Superstructure;
import org.team11785.starforge.superstructure.SuperstructureState;

/**
 * Requests a state and finishes when the superstructure is stopped there. Before the mechanisms are
 * homed it waits for homing, so an auto's first move is safe.
 */
public class GoToState extends Command {
  private final Superstructure superstructure;
  private final SuperstructureState state;

  public GoToState(Superstructure superstructure, SuperstructureState state) {
    this.superstructure = superstructure;
    this.state = state;
    addRequirements(superstructure);
  }

  @Override
  public void initialize() {
    superstructure.request(state);
  }

  @Override
  public boolean isFinished() {
    return superstructure.isAt(state);
  }
}
