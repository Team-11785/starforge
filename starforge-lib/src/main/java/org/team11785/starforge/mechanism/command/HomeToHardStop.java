package org.team11785.starforge.mechanism.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.mechanism.homing.HardStopHoming;
import org.team11785.starforge.mechanism.homing.Homeable;
import org.team11785.starforge.mechanism.homing.HomingSettings;

/**
 * Homes an elevator or pivot: drives slowly into its hard stop with the soft limits ignored until
 * it stalls for the set number of loops, then zeroes there and holds. Interrupted, it only stops.
 * Add {@code withTimeout} so a missing stop cannot drive forever.
 */
public class HomeToHardStop extends Command {
  private final HardStopHoming homing;
  private boolean atStop = false;

  public HomeToHardStop(Homeable mechanism, HomingSettings settings) {
    homing = new HardStopHoming(mechanism, settings);
    addRequirements(mechanism);
  }

  @Override
  public void initialize() {
    atStop = false;
    homing.start();
  }

  @Override
  public void execute() {
    atStop = homing.update();
  }

  @Override
  public boolean isFinished() {
    return atStop;
  }

  @Override
  public void end(boolean interrupted) {
    homing.finish();
  }
}
