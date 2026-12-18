package org.team11785.starforge.mechanism.sim;

/**
 * The frame at the end of a simulated arm, for a wrist mounted on it: tilted by the arm's angle on
 * top of the arm's own mount. The wrist axis is given the arm mount's acceleration; the arm's own
 * swing (centripetal and tangential acceleration of the wrist axis) is not modelled.
 */
public class ArmFrameMotion implements MountMotion {
  private final SimPlant arm;
  private final MountMotion armMount;

  public ArmFrameMotion(SimPlant arm, MountMotion armMount) {
    this.arm = arm;
    this.armMount = armMount;
  }

  @Override
  public double frameAngleRadians() {
    return armMount.frameAngleRadians() + arm.position();
  }

  @Override
  public double horizontalAccelerationMetersPerSecondSquared() {
    return armMount.horizontalAccelerationMetersPerSecondSquared();
  }

  @Override
  public double verticalAccelerationMetersPerSecondSquared() {
    return armMount.verticalAccelerationMetersPerSecondSquared();
  }
}
