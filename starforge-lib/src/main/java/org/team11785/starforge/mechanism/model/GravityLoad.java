package org.team11785.starforge.mechanism.model;

/** How much of kG applies at a given mechanism position. */
public interface GravityLoad {
  double kGScale(double position);
}
