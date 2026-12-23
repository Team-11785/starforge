package org.team11785.starforge.motion;

/** A profile's setpoint, changed in place so a step allocates nothing. */
public class ProfileState {
  public double position;
  public double velocity;

  public ProfileState() {
    this(0.0, 0.0);
  }

  public ProfileState(double position, double velocity) {
    set(position, velocity);
  }

  public void set(double newPosition, double newVelocity) {
    position = newPosition;
    velocity = newVelocity;
  }
}
