package org.team11785.starforge.mechanism.config;

/** Where a Talon FX reads one hardware limit from. */
public enum LimitSwitchSourceType {
  DISABLED,
  /** The switch wired to the Talon FX's own limit pins (through a breakout board). */
  TALON_PIN,
  REMOTE_CANDI_S1,
  REMOTE_CANDI_S2,
  REMOTE_CANCODER,
  REMOTE_CANRANGE
}
