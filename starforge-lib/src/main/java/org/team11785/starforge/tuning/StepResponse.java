package org.team11785.starforge.tuning;

/**
 * How a mechanism answered a step, in its own units.
 *
 * @param reachSeconds time until the value first came within tolerance, NaN if it never did
 * @param settleSeconds time after which the value stayed within tolerance, NaN if it never did
 * @param overshoot the farthest the value went past the target, 0 if it never did
 */
public record StepResponse(double reachSeconds, double settleSeconds, double overshoot) {

  /** Whether it settled in time without overshooting too far. */
  public boolean passes(double maxSettleSeconds, double maxOvershoot) {
    return settleSeconds <= maxSettleSeconds && overshoot <= maxOvershoot;
  }
}
