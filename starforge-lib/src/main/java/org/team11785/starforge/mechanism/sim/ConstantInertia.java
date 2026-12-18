package org.team11785.starforge.mechanism.sim;

/** The same mass or moment of inertia everywhere. */
public class ConstantInertia implements InertiaSource {
  private final double inertia;

  public ConstantInertia(double inertia) {
    this.inertia = inertia;
  }

  @Override
  public double inertiaAt(double position) {
    return inertia;
  }
}
