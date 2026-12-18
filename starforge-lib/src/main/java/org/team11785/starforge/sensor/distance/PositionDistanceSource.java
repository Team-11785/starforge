package org.team11785.starforge.sensor.distance;

import org.team11785.starforge.sensor.MechanismTruth;

/**
 * A distance that moves with a simulated mechanism, for example a sensor on the carriage looking
 * down at the floor: distance = metersAtZero + metersPerUnit × position.
 */
public class PositionDistanceSource implements SimDistanceSource {
  private final MechanismTruth mechanism;
  private final double metersAtZero;
  private final double metersPerUnit;

  public PositionDistanceSource(
      MechanismTruth mechanism, double metersAtZero, double metersPerUnit) {
    this.mechanism = mechanism;
    this.metersAtZero = metersAtZero;
    this.metersPerUnit = metersPerUnit;
  }

  @Override
  public double trueDistanceMeters() {
    return metersAtZero + metersPerUnit * mechanism.position();
  }
}
