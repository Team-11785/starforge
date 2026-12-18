package org.team11785.starforge.swerve.io.navx;

import com.studica.frc.AHRS;
import java.util.function.DoubleSupplier;

/** The NavX yaw in degrees (clockwise positive), sampled by the odometry thread. */
class NavXYaw implements DoubleSupplier {
  private final AHRS navX;

  NavXYaw(AHRS navX) {
    this.navX = navX;
  }

  @Override
  public double getAsDouble() {
    return navX.getYaw();
  }
}
