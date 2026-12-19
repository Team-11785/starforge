package org.team11785.starforge.mechanism.config;

/**
 * A mechanism's hardware limit switches, read by its Talon FX or Spark. A bottom switch with
 * auto-set re-zeroes an elevator every time it is hit, so belt skips never accumulate.
 *
 * @param forward the limit in the positive direction (top, arm raised)
 * @param reverse the limit in the negative direction (bottom, arm lowered)
 */
public record HardwareLimits(LimitSwitchSource forward, LimitSwitchSource reverse) {
  public static final HardwareLimits NONE =
      new HardwareLimits(LimitSwitchSource.DISABLED, LimitSwitchSource.DISABLED);

  /** Only a bottom switch on the Talon pin that zeroes the mechanism at {@code position}. */
  public static HardwareLimits reverseHome(boolean normallyClosed, double position) {
    return new HardwareLimits(
        LimitSwitchSource.DISABLED,
        LimitSwitchSource.talonPin(normallyClosed).withAutoset(position));
  }

  /** Only a bottom switch on a Spark's data port that zeroes the mechanism at {@code position}. */
  public static HardwareLimits reverseHomeOnSpark(boolean normallyClosed, double position) {
    return new HardwareLimits(
        LimitSwitchSource.DISABLED,
        LimitSwitchSource.sparkDataPort(normallyClosed).withAutoset(position));
  }

  public boolean anyEnabled() {
    return forward.enabled() || reverse.enabled();
  }
}
