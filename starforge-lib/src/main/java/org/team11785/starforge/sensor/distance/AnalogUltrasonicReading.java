package org.team11785.starforge.sensor.distance;

/**
 * Turns an analog ultrasonic voltage into inputs. An unplugged analog input floats near 0 V, below
 * anything a powered sensor outputs, so a near-zero voltage counts as disconnected.
 */
public class AnalogUltrasonicReading {
  private static final double UNPLUGGED_BELOW_VOLTS = 0.02;
  private static final double NO_SIGNAL_STRENGTH = 0.0;

  private final AnalogUltrasonicConfig config;

  public AnalogUltrasonicReading(AnalogUltrasonicConfig config) {
    this.config = config;
  }

  public void fill(DistanceSensorIOInputs inputs, double volts) {
    boolean connected = volts > UNPLUGGED_BELOW_VOLTS;
    DistanceInputsFill.fill(
        inputs,
        config.distanceMeters(volts),
        connected,
        connected,
        NO_SIGNAL_STRENGTH,
        config.range());
  }
}
