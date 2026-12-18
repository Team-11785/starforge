package org.team11785.starforge.mechanism.pivot.io;

/** A pivot's motors. The default methods do nothing, which is what replay needs. */
public interface PivotIO {
  default void updateInputs(PivotIOInputs inputs) {}

  default void runVoltage(double volts) {}

  /** Starts a profiled move (Motion Magic) to an angle already within the soft limits. */
  default void runToAngle(double angleRadians) {}

  default void stop() {}

  default void resetAngle(double angleRadians) {}
}
