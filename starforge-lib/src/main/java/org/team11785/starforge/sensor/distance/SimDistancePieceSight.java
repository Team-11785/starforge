package org.team11785.starforge.sensor.distance;

import org.team11785.starforge.simulation.gamepiece.HeldPieceSensor;

/**
 * A simulated distance read as "piece there or not": closer than the threshold means a piece. Lets
 * a roller's {@code PieceSensorIOSim} read any {@link SimDistanceSource} without noise or debounce;
 * for those, use a {@code DistanceSensorIOSim} wrapped in a {@code DistancePieceSensor}.
 */
public class SimDistancePieceSight implements HeldPieceSensor {
  private final SimDistanceSource source;
  private final double thresholdMeters;

  public SimDistancePieceSight(SimDistanceSource source, double thresholdMeters) {
    this.source = source;
    this.thresholdMeters = thresholdMeters;
  }

  @Override
  public boolean isPieceHeld() {
    return source.trueDistanceMeters() < thresholdMeters;
  }
}
