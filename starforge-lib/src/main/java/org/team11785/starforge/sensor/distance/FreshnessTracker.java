package org.team11785.starforge.sensor.distance;

/** A sensor is alive while it produced a good reading within the last few loops. */
public class FreshnessTracker {
  private final int staleLoops;
  private int loopsSinceFresh;

  public FreshnessTracker(int staleLoops) {
    this.staleLoops = staleLoops;
    loopsSinceFresh = staleLoops;
  }

  /** Adds one loop; true while the last fresh reading is recent enough. */
  public boolean update(boolean freshReading) {
    loopsSinceFresh = freshReading ? 0 : Math.min(loopsSinceFresh + 1, staleLoops);
    return loopsSinceFresh < staleLoops;
  }
}
