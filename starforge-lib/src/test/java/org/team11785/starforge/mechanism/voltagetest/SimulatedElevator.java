package org.team11785.starforge.mechanism.voltagetest;

import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;

/** An elevator plant a voltage pass can push without a subsystem or a robot. */
final class SimulatedElevator implements VoltageTestTarget {
  private final ElevatorIOSim io;
  private final ElevatorIOInputs inputs = new ElevatorIOInputs();
  private final SoftLimits travel;

  SimulatedElevator(ElevatorConfig config, SimPlantOptions options) {
    io = new ElevatorIOSim(config, SimEnvironment.nominal(), options);
    travel = config.travel();
  }

  void moveTo(double height, int loops) {
    io.runToHeight(height);
    for (int i = 0; i < loops; i++) {
      step();
    }
  }

  void step() {
    io.updateInputs(inputs);
  }

  @Override
  public void runVoltage(double volts) {
    io.runVoltage(volts);
  }

  @Override
  public void stop() {
    io.stop();
  }

  @Override
  public double testPosition() {
    return inputs.positionMeters;
  }

  @Override
  public double testVelocity() {
    return inputs.velocityMetersPerSecond;
  }

  @Override
  public SoftLimits testTravel() {
    return travel;
  }
}
