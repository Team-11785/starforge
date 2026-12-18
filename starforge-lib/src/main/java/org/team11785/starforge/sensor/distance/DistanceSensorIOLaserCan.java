package org.team11785.starforge.sensor.distance;

/**
 * Stub: a LaserCAN (Grapple Robotics) needs the GrappleLib vendordep, which Starforge does not
 * have. It always reports disconnected and invalid, so a robot that wires it by mistake sees the
 * dropout instead of a fake distance.
 *
 * <p>To use a LaserCAN, add GrappleLib to the robot project and write this class there:
 *
 * <pre>{@code
 * public class DistanceSensorIOLaserCan implements DistanceSensorIO {
 *   private static final double MILLIMETERS_PER_METER = 1000.0;
 *   private final LaserCan laser;
 *   private final DistanceRange range;
 *
 *   public DistanceSensorIOLaserCan(int canId, DistanceRange range) {
 *     laser = new LaserCan(canId);
 *     laser.setRangingMode(LaserCan.RangingMode.SHORT);
 *     laser.setTimingBudget(LaserCan.TimingBudget.TIMING_BUDGET_20MS);
 *     this.range = range;
 *   }
 *
 *   public void updateInputs(DistanceSensorIOInputs inputs) {
 *     LaserCan.Measurement measurement = laser.getMeasurement();
 *     inputs.connected = measurement != null;
 *     boolean measured =
 *         inputs.connected && measurement.status == LaserCan.LASERCAN_STATUS_VALID_MEASUREMENT;
 *     inputs.distanceMeters = measured ? measurement.distance_mm / MILLIMETERS_PER_METER : 0.0;
 *     inputs.valid = measured && range.contains(inputs.distanceMeters);
 *     inputs.signalStrength = measured ? measurement.ambient : 0.0;
 *   }
 * }
 * }</pre>
 *
 * Call {@code setRangingMode}/{@code setTimingBudget} inside a try block: they throw {@code
 * ConfigurationFailedException}. {@code getMeasurement()} allocates a small object each call.
 */
public class DistanceSensorIOLaserCan implements DistanceSensorIO {
  private final int canId;

  public DistanceSensorIOLaserCan(int canId) {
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
