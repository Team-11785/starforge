package org.team11785.starforge.mechanism.command;

import org.team11785.starforge.mechanism.roller.Roller;
import org.wpilib.command2.Command;

/** Runs a roller at a fixed voltage for as long as the command runs, then stops it. */
public class RunRollerAtVolts extends Command {
  private final Roller roller;
  private final double volts;

  public RunRollerAtVolts(Roller roller, double volts) {
    this.roller = roller;
    this.volts = volts;
    addRequirements(roller);
  }

  @Override
  public void initialize() {
    roller.runVoltage(volts);
  }

  @Override
  public void end(boolean interrupted) {
    roller.stop();
  }
}
