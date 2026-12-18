package org.team11785.starforge.sensor.limit;

/** A limit switch or hall-effect sensor. The default does nothing, which is what replay needs. */
public interface LimitSwitchIO {
  default void updateInputs(LimitSwitchIOInputs inputs) {}
}
