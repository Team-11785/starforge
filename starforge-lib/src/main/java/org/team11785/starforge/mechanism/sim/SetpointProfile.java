package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.MotionConstraints;

/** Generates the moving setpoint a profiled position move follows, without allocating. */
public interface SetpointProfile {
  void reset(double position, double velocity);

  void advance(double goalPosition, double dtSeconds);

  /** Switches the cruise velocity and acceleration; the move in progress continues from here. */
  void useConstraints(MotionConstraints constraints);

  double position();

  double velocity();

  double acceleration();
}
