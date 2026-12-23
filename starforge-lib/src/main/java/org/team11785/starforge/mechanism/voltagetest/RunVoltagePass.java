package org.team11785.starforge.mechanism.voltagetest;

import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.Command;
import org.wpilib.system.Timer;

/** Runs one {@link VoltagePass} and logs its name under {@code <Name>/VoltageTest/Pass}. */
public class RunVoltagePass extends Command {
  private static final String NOT_RUNNING = "None";

  private final VoltageTestable mechanism;
  private final VoltagePass pass;
  private final Timer timer = new Timer();
  private final String passKey;

  public RunVoltagePass(VoltageTestable mechanism, VoltagePass pass) {
    this.mechanism = mechanism;
    this.pass = pass;
    passKey = mechanism.getName() + "/VoltageTest/Pass";
    addRequirements(mechanism);
  }

  @Override
  public void initialize() {
    timer.restart();
    Logger.recordOutput(passKey, pass.name());
  }

  @Override
  public void execute() {
    pass.push(timer.get());
  }

  @Override
  public boolean isFinished() {
    return pass.isFinished(timer.get());
  }

  @Override
  public void end(boolean interrupted) {
    mechanism.stop();
    Logger.recordOutput(passKey, NOT_RUNNING);
  }
}
