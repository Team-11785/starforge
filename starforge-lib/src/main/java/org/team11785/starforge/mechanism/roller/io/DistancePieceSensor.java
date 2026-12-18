package org.team11785.starforge.mechanism.roller.io;

import org.team11785.starforge.sensor.distance.DistanceSensor;

/**
 * A piece sensor made from any distance sensor (CANrange, ultrasonic, LaserCAN, sim). The distance
 * sensor must be in the robot's {@code SensorRefreshGroup}; the roller IO calls {@link
 * #updateInputs} once per loop, which advances the debounce.
 */
public class DistancePieceSensor implements PieceSensorIO {
  private final DistanceSensor sensor;
  private final PieceFromDistance detector;

  public DistancePieceSensor(DistanceSensor sensor, DistancePieceSettings settings) {
    this.sensor = sensor;
    detector = new PieceFromDistance(settings);
  }

  @Override
  public void updateInputs(PieceSensorIOInputs inputs) {
    inputs.tripped = detector.update(sensor.distanceMeters(), sensor.valid());
    inputs.connected = sensor.connected();
  }
}
