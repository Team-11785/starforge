package org.team11785.starforge.sensor;

/** A mechanism that sits wherever a test puts it. */
public class FixedTruth implements MechanismTruth {
  private double position;
  private double velocity;

  public FixedTruth(double position) {
    this.position = position;
  }

  public void moveTo(double newPosition, double newVelocity) {
    position = newPosition;
    velocity = newVelocity;
  }

  @Override
  public double position() {
    return position;
  }

  @Override
  public double velocity() {
    return velocity;
  }
}
