package org.team11785.starforge.aiming.ready;

/** Strategy: one reason the robot may not shoot. */
public interface ReadyCheck {
  boolean passes(ShotConditions conditions);

  /** What to report when it does not pass. */
  ShotBlocker blocker();
}
