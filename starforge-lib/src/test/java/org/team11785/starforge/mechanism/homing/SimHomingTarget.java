package org.team11785.starforge.mechanism.homing;

import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;

/** A simulated elevator as a homing target, standing in for the {@code Elevator} subsystem. */
class SimHomingTarget implements HomingTarget {
  private final ElevatorIOSim io;
  private final ElevatorIOInputs inputs;

  SimHomingTarget(ElevatorIOSim io, ElevatorIOInputs inputs) {
    this.io = io;
    this.inputs = inputs;
  }

  @Override
  public void runHomingVoltage(double volts) {
    io.runHomingVoltage(volts);
  }

  @Override
  public double statorCurrentAmps() {
    return inputs.statorCurrentAmps;
  }

  @Override
  public double homingSpeed() {
    return inputs.velocityMetersPerSecond;
  }

  @Override
  public void finishHoming(double stopPosition) {
    io.resetHeight(stopPosition);
    io.runToHeight(stopPosition);
  }

  @Override
  public void stop() {
    io.stop();
  }
}
