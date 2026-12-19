package org.team11785.starforge.hardware.rev;

/** Counts soft-limit changes and remembers the last one. */
class RecordingSoftLimitSwitch implements SoftLimitSwitch {
  int changes = 0;
  boolean enabled = true;

  @Override
  public void enableSoftLimits(boolean enabled) {
    changes++;
    this.enabled = enabled;
  }
}
