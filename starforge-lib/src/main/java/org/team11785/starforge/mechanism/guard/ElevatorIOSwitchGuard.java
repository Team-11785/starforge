package org.team11785.starforge.mechanism.guard;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIO;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;

/**
 * An elevator IO that stops when it is driving into a pressed Systemcore switch: voltage toward it
 * is zeroed at once, and each loop a move or voltage still heading into it is stopped. About 20 ms
 * slower than a Talon hardware limit.
 */
public class ElevatorIOSwitchGuard implements ElevatorIO {
  private final ElevatorIO motor;
  private final OutputGuard guard;
  private final GuardedCommand command = new GuardedCommand();

  public ElevatorIOSwitchGuard(ElevatorIO motor, OutputGuard guard) {
    this.motor = motor;
    this.guard = guard;
  }

  @Override
  public void updateInputs(ElevatorIOInputs inputs) {
    motor.updateInputs(inputs);
    if (guard.blocks(command.direction(inputs.positionMeters))) {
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
  public void runToHeight(double heightMeters) {
    command.goal(heightMeters);
    motor.runToHeight(heightMeters);
  }

  @Override
  public void stop() {
    command.stopped();
    motor.stop();
  }

  @Override
  public void resetHeight(double heightMeters) {
    motor.resetHeight(heightMeters);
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
