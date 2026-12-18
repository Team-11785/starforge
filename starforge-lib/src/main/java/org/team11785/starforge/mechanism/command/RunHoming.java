package org.team11785.starforge.mechanism.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.mechanism.homing.Homeable;
import org.team11785.starforge.mechanism.homing.HomingProcedure;

/**
 * Runs any homing procedure (hard stop, limit switch) on a mechanism until it finds its reference,
 * then zeroes and holds. Interrupted, it only stops. Add {@code withTimeout}.
 */
public class RunHoming extends Command {
  private final HomingProcedure homing;
  private boolean found = false;

  public RunHoming(Homeable mechanism, HomingProcedure homing) {
    this.homing = homing;
    addRequirements(mechanism);
  }

  @Override
  public void initialize() {
    found = false;
    homing.start();
  }

  @Override
  public void execute() {
    found = homing.update();
  }

  @Override
  public boolean isFinished() {
    return found;
  }

  @Override
  public void end(boolean interrupted) {
    homing.finish();
  }
}
