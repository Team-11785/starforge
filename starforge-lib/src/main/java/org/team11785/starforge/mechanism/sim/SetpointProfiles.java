package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/** Picks the simulated profile that matches the Motion Magic request the Talon would use. */
public final class SetpointProfiles {
  private SetpointProfiles() {}

  public static SetpointProfile matching(
      MotionConstraints constraints, MechanismGains gains, double maxVolts) {
    return switch (constraints.shape()) {
      case TRAPEZOID -> new TrapezoidSetpoints(constraints);
      case EXPONENTIAL -> new ExponentialSetpoints(gains, maxVolts);
    };
  }
}
