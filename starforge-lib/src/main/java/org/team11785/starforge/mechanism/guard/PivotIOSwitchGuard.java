package org.team11785.starforge.mechanism.guard;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.pivot.io.PivotIO;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;

/** A pivot IO guarded by Systemcore switches. See {@link ElevatorIOSwitchGuard}. */
public class PivotIOSwitchGuard implements PivotIO {
  private final PivotIO motor;
  private final OutputGuard guard;
  private final GuardedCommand command = new GuardedCommand();

  public PivotIOSwitchGuard(PivotIO motor, OutputGuard guard) {
    this.motor = motor;
    this.guard = guard;
  }

  @Override
  public void updateInputs(PivotIOInputs inputs) {
    motor.updateInputs(inputs);
    if (guard.blocks(command.direction(inputs.positionRadians))) {
      stop();
    }
  }

  @Override
  public void runVoltage(double volts) {
    command.voltage(volts);
    motor.runVoltage(guard.allowedVolts(volts));
  }

  @Override
  public void runHomingVoltage(double volts) {
    command.voltage(volts);
    motor.runHomingVoltage(guard.allowedVolts(volts));
  }

  @Override
  public void runToAngle(double angleRadians) {
    command.goal(angleRadians);
    motor.runToAngle(angleRadians);
  }

  @Override
  public void stop() {
    command.stopped();
    motor.stop();
  }

  @Override
  public void resetAngle(double angleRadians) {
    motor.resetAngle(angleRadians);
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    motor.useMotion(constraints);
  }

  @Override
  public void useGains(MechanismGains gains) {
    motor.useGains(gains);
  }
}
