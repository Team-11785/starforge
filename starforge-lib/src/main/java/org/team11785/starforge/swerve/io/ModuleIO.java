package org.team11785.starforge.swerve.io;

import org.wpilib.math.geometry.Rotation2d;

/** One swerve module's motors and encoder. The default methods do nothing, which replay needs. */
public interface ModuleIO {
  default void updateInputs(ModuleIOInputs inputs) {}

  /** Volts in voltage mode, amps in torque-current mode. */
  default void setDriveOpenLoop(double output) {}

  /** Volts in voltage mode, amps in torque-current mode. */
  default void setTurnOpenLoop(double output) {}

  /** The acceleration is the feedforward kA works on; 0 holds a steady speed. */
  default void setDriveVelocity(double velocityRadPerSec, double accelerationRadPerSecSq) {}

  default void setTurnPosition(Rotation2d rotation) {}
}
