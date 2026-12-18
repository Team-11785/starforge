package org.team11785.starforge.mechanism.seed;

/** Where a mechanism really is according to a sensor outside the motor, when it knows. */
public interface ExternalPositionSource {
  /** False while the sensor is disconnected, or (for a switch) not pressed. */
  boolean available();

  /** The position in mechanism units; meaningful only while {@link #available()}. */
  double position();
}
