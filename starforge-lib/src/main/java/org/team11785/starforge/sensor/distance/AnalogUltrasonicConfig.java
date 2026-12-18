package org.team11785.starforge.sensor.distance;

/**
 * An analog ultrasonic sensor (MaxBotix MB10xx/MB12xx style) on a roboRIO analog input. Its output
 * voltage is proportional to distance: a MaxBotix LV-MaxSonar gives Vcc/512 per inch, about 2.6 m/V
 * on the roboRIO's 5 V.
 *
 * @param channel the analog input
 * @param metersPerVolt the sensor's scale
 * @param offsetMeters added after scaling, for a sensor mounted behind the reference point
 * @param range the distances it reads reliably
 */
public record AnalogUltrasonicConfig(
    int channel, double metersPerVolt, double offsetMeters, DistanceRange range) {
  public double distanceMeters(double volts) {
    return volts * metersPerVolt + offsetMeters;
  }
}
