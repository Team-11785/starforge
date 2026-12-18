package org.team11785.starforge.swerve.io;

import edu.wpi.first.math.geometry.Rotation2d;

/** One swerve module's motors and encoder. The default methods do nothing, which replay needs. */
public interface ModuleIO {
  default void updateInputs(ModuleIOInputs inputs) {}

  /** Volts in voltage mode, amps in torque-current mode. */
  default void setDriveOpenLoop(double output) {}

  /** Volts in voltage mode, amps in torque-current mode. */
  default void setTurnOpenLoop(double output) {}

  default void setDriveVelocity(double velocityRadPerSec) {}

  default void setTurnPosition(Rotation2d rotation) {}
}
