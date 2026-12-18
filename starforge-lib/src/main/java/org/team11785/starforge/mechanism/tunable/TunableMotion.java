package org.team11785.starforge.mechanism.tunable;

import org.team11785.starforge.mechanism.config.MotionConstraints;

/**
 * Cruise velocity, acceleration and jerk under {@code <prefix>/...}, built into constraints only
 * when one changes. The profile shape is not tunable.
 */
public class TunableMotion {
  private static final int CRUISE = 0;
  private static final int ACCELERATION = 1;
  private static final int JERK = 2;

  private final TunableValues values;
  private MotionConstraints motion;

  public TunableMotion(String prefix, MotionConstraints defaults, TunableNumbers source) {
    values =
        new TunableValues(
            source.number(prefix + "/CruiseVelocity", defaults.cruiseVelocity()),
            source.number(prefix + "/Acceleration", defaults.acceleration()),
            source.number(prefix + "/Jerk", defaults.jerk()));
    motion = defaults;
  }

  public static TunableMotion fixed(MotionConstraints motion) {
    return new TunableMotion("", motion, new FixedNumbers());
  }

  /** True once after any value changed; {@link #motion()} then holds the new constraints. */
  public boolean changed() {
    if (!values.refresh()) {
      return false;
    }
    motion =
        new MotionConstraints(
            values.value(CRUISE), values.value(ACCELERATION), values.value(JERK), motion.shape());
    return true;
  }

  public MotionConstraints motion() {
    return motion;
  }
}
