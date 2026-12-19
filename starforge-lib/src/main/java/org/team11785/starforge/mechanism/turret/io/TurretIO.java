package org.team11785.starforge.mechanism.turret.io;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/** A turret's motors. The default methods do nothing, which is what replay needs. */
public interface TurretIO {
  default void updateInputs(TurretIOInputs inputs) {}

  default void runVoltage(double volts) {}

  /** Starts a profiled move (Motion Magic) to an angle already inside the cable wrap. */
  default void runToAngle(double angleRadians) {}

  /**
   * Follows a moving angle with a position loop plus a velocity feedforward, for aiming while the
   * robot moves. Only for small errors: there is no profile.
   */
  default void trackAngle(double angleRadians, double velocityRadiansPerSecond) {}

  default void stop() {}

  /** Sets what the encoder reads now; the turret does not move. */
  default void resetAngle(double angleRadians) {}

  default void useMotion(MotionConstraints constraints) {}

  default void useGains(MechanismGains gains) {}
}
