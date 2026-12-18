package org.team11785.starforge.feedback.rumble;

/** One strength for as long as the request is active. */
public final class SteadyRumble implements RumblePattern {
  private final double strength;

  public SteadyRumble(double strength) {
    this.strength = strength;
  }

  @Override
  public double strengthAt(double secondsInState) {
    return strength;
  }

  @Override
  public boolean isFinishedAt(double secondsInState) {
    return false;
  }
}
