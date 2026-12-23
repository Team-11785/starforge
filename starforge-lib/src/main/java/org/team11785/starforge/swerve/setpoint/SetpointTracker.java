package org.team11785.starforge.swerve.setpoint;

import org.team11785.starforge.swerve.DriveConfig;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * Carries the drive's setpoint from loop to loop: each one starts from the last, but never far from
 * what the wheels really do, so a robot held against a wall or a defender answers a reversed stick
 * at once. Plain math: no robot needed.
 */
public class SetpointTracker {
  static final double MOST_AHEAD_METERS_PER_SEC = 1.5;

  private static final ChassisVelocities STANDING_STILL = new ChassisVelocities();

  private final SetpointPlanner planner;
  private final Translation2d[] moduleTranslations;
  private final double topSpeedMetersPerSec;
  private ChassisVelocities last = STANDING_STILL;
  private boolean following = false;

  public SetpointTracker(SetpointPlanner planner, DriveConfig config) {
    this.planner = planner;
    moduleTranslations = config.moduleTranslations();
    topSpeedMetersPerSec = config.maxLinearSpeedMetersPerSec();
  }

  /**
   * @param measured the robot-relative velocity the wheels show
   * @param requested the robot-relative velocity wanted; one that is not a number counts as a stop
   */
  public DriveSetpoint next(
      ChassisVelocities measured, ChassisVelocities requested, double loopSeconds) {
    ChassisVelocities wanted =
        isFinite(requested) ? limitedTo(topSpeedMetersPerSec, requested) : STANDING_STILL;
    DriveSetpoint setpoint = planner.plan(startingFrom(measured), wanted, loopSeconds);
    last = setpoint.velocities();
    following = true;
    return setpoint;
  }

  /** Something else moves the robot now; the next setpoint starts from the measured velocity. */
  public void release() {
    following = false;
  }

  /** The last setpoint was a standstill. */
  public boolean isStopped() {
    return following && last.vx == 0.0 && last.vy == 0.0 && last.omega == 0.0;
  }

  private ChassisVelocities startingFrom(ChassisVelocities measured) {
    return following
        ? measured.plus(limitedTo(MOST_AHEAD_METERS_PER_SEC, last.minus(measured)))
        : measured;
  }

  /** Scales driving and turning together until no wheel is faster than the limit. */
  private ChassisVelocities limitedTo(double limit, ChassisVelocities velocities) {
    double fastest = fastestWheel(velocities);
    return fastest <= limit ? velocities : velocities.times(limit / fastest);
  }

  private double fastestWheel(ChassisVelocities velocities) {
    double fastest = 0.0;
    for (Translation2d module : moduleTranslations) {
      double x = velocities.vx - velocities.omega * module.getY();
      double y = velocities.vy + velocities.omega * module.getX();
      fastest = Math.max(fastest, Math.hypot(x, y));
    }
    return fastest;
  }

  private static boolean isFinite(ChassisVelocities velocities) {
    return Double.isFinite(velocities.vx + velocities.vy + velocities.omega);
  }
}
