package org.team11785.starforge.feedback.led.status;

/** Driver Station state the test sets by hand. */
class FakeMatchState implements MatchState {
  boolean enabled;
  boolean teleop;
  double matchTimeSeconds = -1;
  boolean red;
  boolean blue;

  @Override
  public boolean isEnabled() {
    return enabled;
  }

  @Override
  public boolean isTeleop() {
    return teleop;
  }

  @Override
  public double matchTimeSeconds() {
    return matchTimeSeconds;
  }

  @Override
  public boolean isRedAlliance() {
    return red;
  }

  @Override
  public boolean isBlueAlliance() {
    return blue;
  }
}
