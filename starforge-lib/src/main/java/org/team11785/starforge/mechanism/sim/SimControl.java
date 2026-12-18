package org.team11785.starforge.mechanism.sim;

/** One control mode of the simulated motor controller. */
public interface SimControl {
  /** Called when the controller switches to this mode. */
  void start(double position, double velocity);

  /** The voltage for the next step, before any limits. */
  double volts(double position, double velocity, double dtSeconds);
}
