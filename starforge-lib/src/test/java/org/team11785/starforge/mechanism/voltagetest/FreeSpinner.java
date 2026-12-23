package org.team11785.starforge.mechanism.voltagetest;

import org.team11785.starforge.mechanism.config.SoftLimits;

/** A wheel spinning fast with no ends to run into. */
final class FreeSpinner implements VoltageTestTarget {
  private static final double FAST = -500.0;

  @Override
  public void runVoltage(double volts) {}

  @Override
  public void stop() {}

  @Override
  public double testPosition() {
    return 0.0;
  }

  @Override
  public double testVelocity() {
    return FAST;
  }

  @Override
  public SoftLimits testTravel() {
    return SoftLimits.UNLIMITED;
  }
}
