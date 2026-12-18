package org.team11785.starforge.mechanism.sim;

/** The physics of one mechanism, in mechanism units. */
public interface SimPlant {
  void setInputVolts(double volts);

  void step(double dtSeconds);

  double position();

  double velocity();

  /** Total motor (stator) current of all motors together. */
  double statorCurrentAmps();

  void reset(double position, double velocity);
}
