package org.team11785.starforge.tuning;

/**
 * How one module answered a steer step.
 *
 * @param reachSeconds time until the angle first came within tolerance, NaN if it never did
 * @param settleSeconds time after which the angle stayed within tolerance, NaN if it never did
 * @param overshootDegrees the farthest the angle went past the target, 0 if it never did
 */
public record SteerStepResult(double reachSeconds, double settleSeconds, double overshootDegrees) {

  /** Whether the module settled in time without overshooting too far. */
  public boolean passes(double maxSettleSeconds, double maxOvershootDegrees) {
    return settleSeconds <= maxSettleSeconds && overshootDegrees <= maxOvershootDegrees;
  }
}
