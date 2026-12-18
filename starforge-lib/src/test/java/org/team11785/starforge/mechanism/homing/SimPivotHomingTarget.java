package org.team11785.starforge.mechanism.homing;

import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;

/** A simulated pivot as a homing target, standing in for the {@code PivotArm} subsystem. */
class SimPivotHomingTarget implements HomingTarget {
  private final PivotIOSim io;
  private final PivotIOInputs inputs;

  SimPivotHomingTarget(PivotIOSim io, PivotIOInputs inputs) {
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
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public void finishHoming(double stopPosition) {
    io.resetAngle(stopPosition);
    io.runToAngle(stopPosition);
  }

  @Override
  public void stop() {
    io.stop();
  }
}
