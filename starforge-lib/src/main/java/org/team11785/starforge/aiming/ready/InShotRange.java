package org.team11785.starforge.aiming.ready;

/** The distance is inside the shot map; outside it the map only repeats its end row. */
public class InShotRange implements ReadyCheck {
  private final double minimumMeters;
  private final double maximumMeters;

  public InShotRange(double minimumMeters, double maximumMeters) {
    this.minimumMeters = minimumMeters;
    this.maximumMeters = maximumMeters;
  }

  @Override
  public boolean passes(ShotConditions conditions) {
    return conditions.distanceMeters >= minimumMeters && conditions.distanceMeters <= maximumMeters;
  }

  @Override
  public ShotBlocker blocker() {
    return ShotBlocker.OUT_OF_RANGE;
  }
}
