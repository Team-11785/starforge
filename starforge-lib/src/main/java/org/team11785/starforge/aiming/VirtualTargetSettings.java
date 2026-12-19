package org.team11785.starforge.aiming;

/**
 * How hard {@link ShootOnTheMove} works to place the virtual target.
 *
 * @param maxIterations at most this many refinements per loop
 * @param convergenceMeters stop once the virtual target moves less than this
 */
public record VirtualTargetSettings(int maxIterations, double convergenceMeters) {
  private static final int DEFAULT_MAX_ITERATIONS = 10;
  private static final double DEFAULT_CONVERGENCE_METERS = 0.001;

  public static final VirtualTargetSettings DEFAULT =
      new VirtualTargetSettings(DEFAULT_MAX_ITERATIONS, DEFAULT_CONVERGENCE_METERS);
}
