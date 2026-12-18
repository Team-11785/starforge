package org.team11785.starforge.mechanism.tunable;

import org.team11785.starforge.mechanism.config.MechanismGains;

/** kP, kD, kS, kG, kV and kA under {@code <prefix>/k?}, built into gains only when one changes. */
public class TunableGains {
  private static final int KP = 0;
  private static final int KD = 1;
  private static final int KS = 2;
  private static final int KG = 3;
  private static final int KV = 4;
  private static final int KA = 5;

  private final TunableValues values;
  private MechanismGains gains;

  public TunableGains(String prefix, MechanismGains defaults, TunableNumbers source) {
    values =
        new TunableValues(
            source.number(prefix + "/kP", defaults.kP()),
            source.number(prefix + "/kD", defaults.kD()),
            source.number(prefix + "/kS", defaults.kS()),
            source.number(prefix + "/kG", defaults.kG()),
            source.number(prefix + "/kV", defaults.kV()),
            source.number(prefix + "/kA", defaults.kA()));
    gains = defaults;
  }

  /** Gains that never change. */
  public static TunableGains fixed(MechanismGains gains) {
    return new TunableGains("", gains, new FixedNumbers());
  }

  /** True once after any gain changed; {@link #gains()} then holds the new values. */
  public boolean changed() {
    if (!values.refresh()) {
      return false;
    }
    gains =
        new MechanismGains(
            values.value(KP),
            values.value(KD),
            values.value(KS),
            values.value(KG),
            values.value(KV),
            values.value(KA));
    return true;
  }

  public MechanismGains gains() {
    return gains;
  }
}
