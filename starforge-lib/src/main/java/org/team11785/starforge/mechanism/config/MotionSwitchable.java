package org.team11785.starforge.mechanism.config;

/** A mechanism whose Motion Magic constraints can be switched while the robot runs. */
public interface MotionSwitchable {
  void useMotion(MotionConstraints constraints);
}
