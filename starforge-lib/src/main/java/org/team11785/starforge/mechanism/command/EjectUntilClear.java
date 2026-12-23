package org.team11785.starforge.mechanism.command;

import org.team11785.starforge.mechanism.roller.Roller;
import org.wpilib.command2.Command;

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
