package org.team11785.starforge.mechanism.seed;

import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;

/** A simulated pivot as a seed target, standing in for the {@code PivotArm} subsystem. */
class SimPivotSeedTarget implements SeedTarget {
  private final PivotIOSim io;
  private final PivotIOInputs inputs;

  SimPivotSeedTarget(PivotIOSim io, PivotIOInputs inputs) {
    this.io = io;
    this.inputs = inputs;
  }

  @Override
  public double seedPosition() {
    return inputs.positionRadians;
  }

  @Override
  public double seedVelocity() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public void reseed(double position) {
    io.resetAngle(position);
  }
}
