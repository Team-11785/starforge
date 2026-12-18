package org.team11785.starforge.mechanism.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.mechanism.roller.Roller;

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
