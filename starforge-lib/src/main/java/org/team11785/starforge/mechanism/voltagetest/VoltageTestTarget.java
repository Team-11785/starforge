package org.team11785.starforge.mechanism.voltagetest;

import org.team11785.starforge.mechanism.config.SoftLimits;

/** What a voltage test needs from a mechanism, in the mechanism's units. */
public interface VoltageTestTarget {
  void runVoltage(double volts);

  void stop();

  double testPosition();

  double testVelocity();

  /** Where it may go; {@link SoftLimits#UNLIMITED} for something that spins freely. */
  SoftLimits testTravel();
}
