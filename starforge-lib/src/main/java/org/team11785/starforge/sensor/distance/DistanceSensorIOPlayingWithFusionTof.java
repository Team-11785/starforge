package org.team11785.starforge.sensor.distance;

/**
 * Stub: a Playing With Fusion Time-of-Flight sensor needs the PlayingWithFusion vendordep, which
 * Starforge does not have. It always reports disconnected and invalid.
 *
 * <p>To use one, add the PlayingWithFusion vendordep to the robot project and write this class
 * there:
 *
 * <pre>{@code
 * public class DistanceSensorIOPlayingWithFusionTof implements DistanceSensorIO {
 *   private static final double MILLIMETERS_PER_METER = 1000.0;
 *   private static final double SAMPLE_TIME_MILLISECONDS = 24.0;
 *   private final TimeOfFlight sensor;
 *   private final DistanceRange range;
 *
 *   public DistanceSensorIOPlayingWithFusionTof(int canId, DistanceRange range) {
 *     sensor = new TimeOfFlight(canId);
 *     sensor.setRangingMode(TimeOfFlight.RangingMode.Short, SAMPLE_TIME_MILLISECONDS);
 *     this.range = range;
 *   }
 *
 *   public void updateInputs(DistanceSensorIOInputs inputs) {
 *     TimeOfFlight.Status status = sensor.getStatus();
 *     inputs.connected = status != TimeOfFlight.Status.Invalid;
 *     inputs.distanceMeters = sensor.getRange() / MILLIMETERS_PER_METER;
 *     inputs.valid = sensor.isRangeValid() && range.contains(inputs.distanceMeters);
 *     inputs.signalStrength = sensor.getAmbientLightLevel();
 *   }
 * }
 * }</pre>
 *
 * The sample time must be at least 24 ms; the sensor then updates a little slower than the loop.
 */
public class DistanceSensorIOPlayingWithFusionTof implements DistanceSensorIO {
  private final int canId;

  public DistanceSensorIOPlayingWithFusionTof(int canId) {
    this.canId = canId;
  }

  public int canId() {
    return canId;
  }

  @Override
  public void updateInputs(DistanceSensorIOInputs inputs) {
    inputs.connected = false;
    inputs.valid = false;
  }
}
