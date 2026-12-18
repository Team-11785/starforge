package org.team11785.starforge.mechanism.sim;

/** A pivot on the robot frame: level and not accelerating. */
public class StationaryMount implements MountMotion {
  @Override
  public double frameAngleRadians() {
    return 0.0;
  }

  @Override
  public double horizontalAccelerationMetersPerSecondSquared() {
    return 0.0;
  }

  @Override
  public double verticalAccelerationMetersPerSecondSquared() {
    return 0.0;
  }
}
