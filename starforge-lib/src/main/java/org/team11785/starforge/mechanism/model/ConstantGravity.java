package org.team11785.starforge.mechanism.model;

/** Elevators: the same load at every height. */
public class ConstantGravity implements GravityLoad {
  private static final double FULL_LOAD = 1.0;

  @Override
  public double kGScale(double position) {
    return FULL_LOAD;
  }
}
