package org.team11785.starforge.sensor.distance;

/**
 * Stub: the REV 2m Distance Sensor on the roboRIO's I2C port needs REV's separate
 * "REV-2m-Distance-Sensor" vendordep (not REVLib), which Starforge does not have. It always reports
 * disconnected and invalid.
 *
 * <p>To use one, add that vendordep to the robot project and write this class there:
 *
 * <pre>{@code
 * public class DistanceSensorIORev2m implements DistanceSensorIO {
 *   private static final double MILLIMETERS_PER_METER = 1000.0;
 *   private final Rev2mDistanceSensor sensor;
 *   private final DistanceRange range;
 *
 *   public DistanceSensorIORev2m(DistanceRange range) {
 *     sensor = new Rev2mDistanceSensor(Rev2mDistanceSensor.Port.kOnboard);
 *     sensor.setDistanceUnits(Rev2mDistanceSensor.Unit.kMillimeters);
 *     sensor.setAutomaticMode(true);
 *     this.range = range;
 *   }
 *
 *   public void updateInputs(DistanceSensorIOInputs inputs) {
 *     inputs.connected = sensor.isEnabled();
 *     inputs.distanceMeters = sensor.getRange() / MILLIMETERS_PER_METER;
 *     inputs.valid = sensor.isRangeValid() && range.contains(inputs.distanceMeters);
 *     inputs.signalStrength = 0.0;
 *   }
 * }
 * }</pre>
 *
 * Use the onboard I2C port only with care: the roboRIO's onboard I2C can lock up the loop. The MXP
 * port ({@code Port.kMXP}) is the usual choice.
 */
public class DistanceSensorIORev2m implements DistanceSensorIO {
  @Override
  public void updateInputs(DistanceSensorIOInputs inputs) {
    inputs.connected = false;
    inputs.valid = false;
  }
}
