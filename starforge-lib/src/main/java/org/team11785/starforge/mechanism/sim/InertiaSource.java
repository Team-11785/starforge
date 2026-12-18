package org.team11785.starforge.mechanism.sim;

/** The mass (kg, linear) or moment of inertia (kg·m², rotary) the motors move at a position. */
public interface InertiaSource {
  double inertiaAt(double position);
}
