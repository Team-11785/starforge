package org.team11785.starforge.hardware.phoenix;

/**
 * What every Phoenix IO needs besides its own configuration: the robot-wide settings, the
 * once-per-loop signal refresh and the high-rate odometry thread. Mechanisms and the swerve drive
 * share one context.
 */
public record PhoenixContext(
    PhoenixSettings settings, PhoenixSignals signals, PhoenixOdometryThread odometryThread) {

  /** A context for robots without a swerve drive: the odometry thread is never started. */
  public PhoenixContext(PhoenixSettings settings, PhoenixSignals signals) {
    this(settings, signals, PhoenixOdometryThread.unused());
  }
}
