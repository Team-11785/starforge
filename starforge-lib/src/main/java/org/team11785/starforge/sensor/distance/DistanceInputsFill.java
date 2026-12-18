package org.team11785.starforge.sensor.distance;

/**
 * Writes one reading into the inputs; a reading is valid only when measured, connected and in
 * range.
 */
final class DistanceInputsFill {
  private DistanceInputsFill() {}

  static void fill(
      DistanceSensorIOInputs inputs,
      double distanceMeters,
      boolean measured,
      boolean connected,
      double signalStrength,
      DistanceRange range) {
    inputs.distanceMeters = distanceMeters;
    inputs.connected = connected;
    inputs.valid = measured && connected && range.contains(distanceMeters);
    inputs.signalStrength = signalStrength;
  }
}
