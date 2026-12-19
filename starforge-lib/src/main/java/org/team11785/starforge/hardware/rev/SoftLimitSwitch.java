package org.team11785.starforge.hardware.rev;

/** Turns a Spark's configured soft limits on or off without touching anything else. */
public interface SoftLimitSwitch {
  void enableSoftLimits(boolean enabled);
}
