package org.team11785.starforge.aiming;

import org.team11785.starforge.aiming.ballistic.DragModel;

/**
 * A piece that loses the launcher's velocity to the air at a steady share per second c, so in a
 * flight of t seconds it drifts for (1 − e^(−c·t)) / c. Tune c on the robot: raise it when shots
 * taken while driving sideways land behind the target, against the drive direction.
 */
public class DragDrift implements PieceDrift {
  private final double decayPerSecond;

  /**
   * @param decayPerSecond the share of the launcher's velocity lost per second, above 0
   */
  public DragDrift(double decayPerSecond) {
    if (!(decayPerSecond > 0.0)) {
      throw new IllegalArgumentException("the drift decay must be above 0, not " + decayPerSecond);
    }
    this.decayPerSecond = decayPerSecond;
  }

  /**
   * A first guess from physics: quadratic drag slows a sideways push by k·|v| per second.
   *
   * @param typicalSpeedMetersPerSec how fast the piece flies on an average shot
   */
  public static DragDrift from(DragModel drag, double typicalSpeedMetersPerSec) {
    return new DragDrift(drag.decelerationPerSpeedSquared() * typicalSpeedMetersPerSec);
  }

  @Override
  public double driftSeconds(double timeOfFlightSeconds) {
    return -Math.expm1(-decayPerSecond * timeOfFlightSeconds) / decayPerSecond;
  }
}
