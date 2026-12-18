package org.team11785.starforge.hardware.phoenix;

/** Whether a Talon's forward and reverse hardware limits are asserted this loop. */
public interface HardLimitState {
  boolean forwardAsserted();

  boolean reverseAsserted();
}
