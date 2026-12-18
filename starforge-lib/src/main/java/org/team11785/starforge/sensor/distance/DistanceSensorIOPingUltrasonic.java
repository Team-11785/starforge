package org.team11785.starforge.sensor.distance;

import edu.wpi.first.wpilibj.Ultrasonic;

/**
 * A ping ultrasonic on two DIOs (WPILib {@link Ultrasonic}). WPILib pings every sensor in turn in
 * the background; with several sensors each one updates more slowly. It counts as disconnected
 * after {@code staleLoops} loops without a valid echo.
 */
public class DistanceSensorIOPingUltrasonic implements DistanceSensorIO {
  private static final double MILLIMETERS_PER_METER = 1000.0;
  private static final double NO_SIGNAL_STRENGTH = 0.0;
  private static final boolean AUTOMATIC_PINGING = true;

  private final Ultrasonic sensor;
  private final DistanceRange range;
  private final FreshnessTracker freshness;

  public DistanceSensorIOPingUltrasonic(PingUltrasonicConfig config) {
    sensor = new Ultrasonic(config.pingChannel(), config.echoChannel());
    Ultrasonic.setAutomaticMode(AUTOMATIC_PINGING);
    range = config.range();
    freshness = new FreshnessTracker(config.staleLoops());
  }

  @Override
  public void updateInputs(DistanceSensorIOInputs inputs) {
    boolean echoed = sensor.isRangeValid();
    boolean connected = freshness.update(echoed);
    double distanceMeters = sensor.getRangeMM() / MILLIMETERS_PER_METER;
    DistanceInputsFill.fill(inputs, distanceMeters, echoed, connected, NO_SIGNAL_STRENGTH, range);
  }
}
