package org.team11785.starforge.mechanism.tunable;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/** The tunable gains and Motion Magic constraints of a position mechanism. */
public record MechanismTuning(TunableGains gains, TunableMotion motion) {

  /** Values that never change. */
  public static MechanismTuning fixed(MechanismGains gains, MotionConstraints motion) {
    return new MechanismTuning(TunableGains.fixed(gains), TunableMotion.fixed(motion));
  }

  /** Dashboard values under {@code /Tuning/<name>/...}, starting from the config. */
  public static MechanismTuning live(
      String name, MechanismGains gains, MotionConstraints motion, TunableNumbers source) {
    return new MechanismTuning(
        new TunableGains(name, gains, source), new TunableMotion(name, motion, source));
  }
}
