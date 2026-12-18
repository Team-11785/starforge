package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;

/** A simulated pivot as a superstructure joint, standing in for {@code PivotJoint}. */
final class SimPivotJoint implements SuperstructureJoint {
  private final PivotConfig config;
  private final PivotIOSim io;
  private final PivotIOInputs inputs = new PivotIOInputs();
  private double goalRadians = Double.NaN;

  SimPivotJoint(PivotConfig config, PivotIOSim io) {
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
  public void setGoal(double angleRadians) {
    goalRadians = config.travel().clamp(angleRadians);
    io.runToAngle(goalRadians);
  }

  @Override
  public boolean atGoal() {
    return Math.abs(inputs.positionRadians - goalRadians) <= config.toleranceRadians();
  }

  @Override
  public double position() {
    return inputs.positionRadians;
  }

  @Override
  public double goal() {
    return goalRadians;
  }

  @Override
  public void hold() {
    setGoal(inputs.positionRadians);
  }
}
