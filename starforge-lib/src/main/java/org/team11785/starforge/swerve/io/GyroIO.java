package org.team11785.starforge.swerve.io;

/** A gyro. The default method reports nothing, which replay and an absent gyro need. */
public interface GyroIO {
  default void updateInputs(GyroIOInputs inputs) {}
}
