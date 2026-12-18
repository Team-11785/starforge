package org.team11785.starforge.mechanism.sim;

/** One control mode of the simulated motor controller. */
public interface SimControl {
  /** Called when the controller switches to this mode, with the sensor's reading. */
  void start(double position, double velocity);

  /**
   * The output for the next step, before any limits: volts, or amps per motor when wrapped by
   * {@link TorqueCurrentControl}.
   */
  double volts(double position, double velocity, double dtSeconds);
}
