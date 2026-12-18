package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.homing.HomingTarget;

/**
 * A simulated elevator as a superstructure joint and homing target, standing in for {@code
 * ElevatorJoint} over the {@code Elevator} subsystem (which needs HAL).
 */
final class SimElevatorJoint implements SuperstructureJoint, HomingTarget {
  private final ElevatorConfig config;
  private final ElevatorIOSim io;
  private final ElevatorIOInputs inputs = new ElevatorIOInputs();
  private double goalMeters = Double.NaN;

  SimElevatorJoint(ElevatorConfig config, ElevatorIOSim io) {
    this.config = config;
    this.io = io;
  }

  void updateInputs() {
    io.updateInputs(inputs);
  }

  @Override
  public String name() {
    return config.name();
  }

  @Override
  public void setGoal(double heightMeters) {
    goalMeters = config.travel().clamp(heightMeters);
    io.runToHeight(goalMeters);
  }

  @Override
  public boolean atGoal() {
    return Math.abs(inputs.positionMeters - goalMeters) <= config.toleranceMeters();
  }

  @Override
  public double position() {
    return inputs.positionMeters;
  }

  @Override
  public double goal() {
    return goalMeters;
  }

  @Override
  public void hold() {
    setGoal(inputs.positionMeters);
  }

  @Override
  public void runHomingVoltage(double volts) {
    goalMeters = Double.NaN;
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
    setGoal(stopPosition);
  }

  @Override
  public void stop() {
    goalMeters = Double.NaN;
    io.stop();
  }
}
