package org.team11785.starforge.operator.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.operator.SelectedState;
import org.team11785.starforge.superstructure.Superstructure;
import org.team11785.starforge.superstructure.SuperstructureState;

/**
 * Requests the selected target's superstructure state, chosen when the command starts, and finishes
 * when the superstructure is stopped there.
 */
public class GoToSelectedState extends Command {
  private final Superstructure superstructure;
  private final SelectedState selectedState;
  private SuperstructureState requested;

  public GoToSelectedState(Superstructure superstructure, SelectedState selectedState) {
    this.superstructure = superstructure;
    this.selectedState = selectedState;
    addRequirements(superstructure);
  }

  @Override
  public void initialize() {
    requested = selectedState.state();
    superstructure.request(requested);
  }

  @Override
  public boolean isFinished() {
    return superstructure.isAt(requested);
  }
}
