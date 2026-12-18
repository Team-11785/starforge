package org.team11785.starforge.mechanism.pivot.io;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/** A pivot's motors. The default methods do nothing, which is what replay needs. */
public interface PivotIO {
  default void updateInputs(PivotIOInputs inputs) {}

  default void runVoltage(double volts) {}

  /** Runs a voltage with the soft limits ignored, to drive into a hard stop when homing. */
  default void runHomingVoltage(double volts) {}

  /** Starts a profiled move (Motion Magic) to an angle already within the soft limits. */
  default void runToAngle(double angleRadians) {}

  default void stop() {}

  /** Sets what the encoder reads now; the arm does not move. */
  default void resetAngle(double angleRadians) {}

  /** Switches the Motion Magic cruise velocity, acceleration and jerk. */
  default void useMotion(MotionConstraints constraints) {}

  default void useGains(MechanismGains gains) {}
}
