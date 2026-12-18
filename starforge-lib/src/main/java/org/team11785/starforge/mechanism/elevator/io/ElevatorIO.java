package org.team11785.starforge.mechanism.elevator.io;

/** An elevator's motors. The default methods do nothing, which is what replay needs. */
public interface ElevatorIO {
  default void updateInputs(ElevatorIOInputs inputs) {}

  default void runVoltage(double volts) {}

  /** Starts a profiled move (Motion Magic) to a height already within the soft limits. */
  default void runToHeight(double heightMeters) {}

  default void stop() {}

  default void resetHeight(double heightMeters) {}
}
