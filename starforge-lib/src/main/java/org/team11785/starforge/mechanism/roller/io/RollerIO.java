package org.team11785.starforge.mechanism.roller.io;

/** A roller's motors. The default methods do nothing, which is what replay needs. */
public interface RollerIO {
  default void updateInputs(RollerIOInputs inputs) {}

  default void runVoltage(double volts) {}

  default void runVelocity(double radiansPerSecond) {}

  default void stop() {}
}
