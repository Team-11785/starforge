package org.team11785.starforge.mechanism.sim;

/** A plant parked at one position, standing in for a parent arm. */
class ConstantPositionPlant implements SimPlant {
  private final double position;

  ConstantPositionPlant(double position) {
    this.position = position;
  }

  @Override
  public void setInputVolts(double volts) {}

  @Override
  public void step(double dtSeconds) {}

  @Override
  public double position() {
    return position;
  }

  @Override
  public double velocity() {
    return 0.0;
  }

  @Override
  public double acceleration() {
    return 0.0;
  }

  @Override
  public double statorCurrentAmps() {
    return 0.0;
  }

  @Override
  public double backEmfVolts() {
    return 0.0;
  }

  @Override
  public double windingResistanceOhms() {
    return 1.0;
  }

  @Override
  public void reset(double newPosition, double newVelocity) {}
}
