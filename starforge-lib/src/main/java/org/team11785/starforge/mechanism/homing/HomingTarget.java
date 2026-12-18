package org.team11785.starforge.mechanism.homing;

/** What homing needs from a mechanism. */
public interface HomingTarget {
  /** Drives with the soft limits ignored. */
  void runHomingVoltage(double volts);

  double statorCurrentAmps();

  double homingSpeed();

  /** Sets the encoder to the stop's position and holds there. */
  void finishHoming(double stopPosition);

  void stop();
}
