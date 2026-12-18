package org.team11785.starforge.sensor.distance;

/** A distance sensor. The default does nothing, which is what replay needs. */
public interface DistanceSensorIO {
  default void updateInputs(DistanceSensorIOInputs inputs) {}
}
