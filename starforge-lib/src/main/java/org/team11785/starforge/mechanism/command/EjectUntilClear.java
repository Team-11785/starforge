package org.team11785.starforge.mechanism.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.mechanism.roller.Roller;

/** Pushes the game piece out at a voltage until the roller no longer holds it, then stops. */
public class EjectUntilClear extends Command {
  private final Roller roller;
  private final double volts;

  public EjectUntilClear(Roller roller, double volts) {
    this.roller = roller;
    this.volts = volts;
    addRequirements(roller);
  }

  @Override
  public void initialize() {
    roller.runVoltage(volts);
  }

  @Override
  public boolean isFinished() {
    return !roller.hasPiece();
  }

  @Override
  public void end(boolean interrupted) {
    roller.stop();
  }
}
