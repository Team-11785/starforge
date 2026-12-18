package org.team11785.starforge.mechanism.flywheel.io;

import org.team11785.starforge.mechanism.config.MechanismGains;

/** A flywheel's motors. The default methods do nothing, which is what replay needs. */
public interface FlywheelIO {
  default void updateInputs(FlywheelIOInputs inputs) {}

  default void runVoltage(double volts) {}

  default void runVelocity(double radiansPerSecond) {}

  default void stop() {}

  default void useGains(MechanismGains gains) {}
}
