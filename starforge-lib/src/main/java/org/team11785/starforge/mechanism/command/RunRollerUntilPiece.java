package org.team11785.starforge.mechanism.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.mechanism.roller.Roller;

/** Runs the roller until it holds a game piece, then stops it. */
public class RunRollerUntilPiece extends Command {
  private final Roller roller;
  private final double volts;

  public RunRollerUntilPiece(Roller roller, double volts) {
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
    return roller.hasPiece();
  }

  @Override
  public void end(boolean interrupted) {
    roller.stop();
  }
}
