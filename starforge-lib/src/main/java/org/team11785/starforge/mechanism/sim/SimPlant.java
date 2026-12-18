package org.team11785.starforge.mechanism.sim;

/** The physics of one mechanism, in mechanism units. */
public interface SimPlant {
  void setInputVolts(double volts);

  void step(double dtSeconds);

  double position();

  double velocity();

  /** The acceleration over the last step, in units/s². */
  double acceleration();

  /** Total motor (stator) current of all motors together. */
  double statorCurrentAmps();

  /** Back-EMF of the motors at the current velocity, in volts. */
  double backEmfVolts();

  /** Winding resistance of all motors together, in ohms. */
  double windingResistanceOhms();

  void reset(double position, double velocity);

  /** The voltage that makes the given total stator current flow at the current velocity. */
  default double voltsForStatorCurrent(double totalStatorAmps) {
    return totalStatorAmps * windingResistanceOhms() + backEmfVolts();
  }
}
