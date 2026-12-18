package org.team11785.starforge.superstructure;

/** What a mechanism counts as when its homing times out. The alert is raised either way. */
public enum OnHomingTimeout {
  /** Trust where the encoder booted (the robot was set up on its stops) and allow transitions. */
  TRUST_BOOT_POSITION(true),
  /** Stay unhomed: no transitions until a re-home reaches the stop. */
  STAY_UNHOMED(false);

  private final boolean countsAsHomed;

  OnHomingTimeout(boolean countsAsHomed) {
    this.countsAsHomed = countsAsHomed;
  }

  public boolean countsAsHomed() {
    return countsAsHomed;
  }
}
