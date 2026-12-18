package org.team11785.starforge.tuning;

/**
 * A steer step answer in degrees: an adapter over {@link StepResponse}, which holds the numbers. It
 * only keeps older steer-step code ({@code result.overshootDegrees()}) compiling.
 *
 * @deprecated use {@link StepResponseTracker#response()}; its overshoot is in degrees when the
 *     tracker tracks degrees.
 */
@Deprecated
public record SteerStepResult(StepResponse response) {

  public double reachSeconds() {
    return response.reachSeconds();
  }

  public double settleSeconds() {
    return response.settleSeconds();
  }

  public double overshootDegrees() {
    return response.overshoot();
  }

  public boolean passes(double maxSettleSeconds, double maxOvershootDegrees) {
    return response.passes(maxSettleSeconds, maxOvershootDegrees);
  }
}
