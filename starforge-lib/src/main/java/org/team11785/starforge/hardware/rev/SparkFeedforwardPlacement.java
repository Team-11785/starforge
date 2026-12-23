package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.ProfileShape;

/**
 * Where a Spark mechanism's kS, kV, kA and kG are computed. On the Spark (REVLib 2026's feedforward
 * config) they run in its 1 kHz loop at MAXMotion's own setpoint, like a Talon's slot gains. On the
 * Systemcore they come from the library's model feedforward and go out as the arbitrary feedforward
 * of each request, so the Spark's own terms must be zero or they would count twice.
 */
public enum SparkFeedforwardPlacement {
  ON_SPARK,
  ROBORIO;

  /** MAXMotion is trapezoidal only, so an exponential profile runs on the Systemcore. */
  public static SparkFeedforwardPlacement forShape(ProfileShape shape) {
    return shape == ProfileShape.EXPONENTIAL ? ROBORIO : ON_SPARK;
  }

  /** The gains whose feedforward terms the Spark itself should apply. */
  public MechanismGains gainsOnSpark(MechanismGains gains) {
    if (this == ON_SPARK) {
      return gains;
    }
    return new MechanismGains(gains.kP(), gains.kD(), 0.0, 0.0, 0.0, 0.0);
  }
}
