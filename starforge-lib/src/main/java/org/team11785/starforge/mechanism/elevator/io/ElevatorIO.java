package org.team11785.starforge.mechanism.elevator.io;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/** An elevator's motors. The default methods do nothing, which is what replay needs. */
public interface ElevatorIO {
  default void updateInputs(ElevatorIOInputs inputs) {}

  default void runVoltage(double volts) {}

  /** Runs a voltage with the soft limits ignored, to drive into a hard stop when homing. */
  default void runHomingVoltage(double volts) {}

  /** Starts a profiled move (Motion Magic) to a height already within the soft limits. */
  default void runToHeight(double heightMeters) {}

  default void stop() {}

  /** Sets what the encoder reads now; the elevator does not move. */
  default void resetHeight(double heightMeters) {}

  /** Switches the Motion Magic cruise velocity, acceleration and jerk. */
  default void useMotion(MotionConstraints constraints) {}

  /** Replaces the base gains (staged elevators keep their per-stage kS, kG and kA). */
  default void useGains(MechanismGains gains) {}
}
