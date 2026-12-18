package org.team11785.starforge.superstructure.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.superstructure.Superstructure;

/**
 * Travels to the home state, homes every mechanism on its hard stop again, and finishes once they
 * are homed. Bind it to an operator button for a slipped belt or a bad boot.
 */
public class RehomeSuperstructure extends Command {
  private final Superstructure superstructure;

  public RehomeSuperstructure(Superstructure superstructure) {
    this.superstructure = superstructure;
    addRequirements(superstructure);
  }

  @Override
  public void initialize() {
    superstructure.requestRehome();
  }

  @Override
  public boolean isFinished() {
    return superstructure.isHomed();
  }
}
