package org.team11785.starforge.sensor.distance;

/**
 * An analog ultrasonic sensor (MaxBotix MB10xx/MB12xx style) on a Systemcore analog input. Its
 * output voltage is proportional to distance: a MaxBotix LV-MaxSonar gives Vcc/512 per inch, about
 * 3.9 m/V when powered from 3.3 V. Systemcore reads 0 to 3.3 V, so a sensor powered from 5 V needs
 * a voltage divider.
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
