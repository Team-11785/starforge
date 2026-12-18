package org.team11785.starforge.mechanism.sim;

/** Generates the moving setpoint a profiled position move follows. */
public interface SetpointProfile {
  void reset(double position, double velocity);

  void advance(double goalPosition, double dtSeconds);

  double position();

  double velocity();

  double acceleration();
}
