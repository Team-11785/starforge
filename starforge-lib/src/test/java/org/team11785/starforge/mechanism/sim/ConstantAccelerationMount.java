package org.team11785.starforge.mechanism.sim;

/** A level mount accelerating straight up. */
class ConstantAccelerationMount implements MountMotion {
  private final double upward;

  ConstantAccelerationMount(double upwardMetersPerSecondSquared) {
    upward = upwardMetersPerSecondSquared;
  }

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
    return upward;
  }
}
