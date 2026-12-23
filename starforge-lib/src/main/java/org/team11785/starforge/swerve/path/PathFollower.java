package org.team11785.starforge.swerve.path;

import org.team11785.starforge.swerve.align.AlignGains;
import org.team11785.starforge.swerve.align.AlignTolerance;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * Drives along a {@link DrivePath}: the path's own velocity plus a push back toward it. When
 * something puts the robot more than {@link #WAIT_BEYOND_METERS} away, the path stands still until
 * the robot is back, so it goes on along the curve instead of cutting across it. Plain math: no
 * robot needed.
 */
public class PathFollower {
  static final double WAIT_BEYOND_METERS = 0.4;
  private static final ChassisVelocities STANDING_STILL = new ChassisVelocities();
  private static final double SETTLE_LIMIT_SECONDS = 0.5;

  private final AlignGains gains;
  private final AlignTolerance tolerance;
  private DrivePath path;
  private PathSample target;
  private double seconds = 0.0;
  private double secondsPastEnd = 0.0;
  private double errorMeters = 0.0;
  private double errorRadians = 0.0;

  public PathFollower(AlignGains gains, AlignTolerance tolerance) {
    this.gains = gains;
    this.tolerance = tolerance;
  }

  public void start(DrivePath newPath) {
    path = newPath;
    seconds = 0.0;
    secondsPastEnd = 0.0;
    errorMeters = 0.0;
    errorRadians = 0.0;
    target = path.at(seconds);
  }

  /** The field-relative velocity to run this loop. */
  public ChassisVelocities calculate(Pose2d robot, double loopSeconds) {
    advance(loopSeconds);
    target = path.at(seconds);
    updateErrors(robot);
    ChassisVelocities planned = isWaiting() ? STANDING_STILL : target.fieldVelocity();
    return new ChassisVelocities(
        planned.vx + gains.translationKp() * (target.pose().getX() - robot.getX()),
        planned.vy + gains.translationKp() * (target.pose().getY() - robot.getY()),
        planned.omega + gains.rotationKp() * errorRadians);
  }

  /** At the end and close enough, or out of patience to get closer. */
  public boolean isFinished() {
    boolean closeEnough = tolerance.isWithin(errorMeters, errorRadians);
    return isPastEnd() && (closeEnough || secondsPastEnd >= SETTLE_LIMIT_SECONDS);
  }

  public Pose2d target() {
    return target.pose();
  }

  public double errorMeters() {
    return errorMeters;
  }

  public double secondsLeft() {
    return path.durationSeconds() - seconds;
  }

  private void advance(double loopSeconds) {
    if (isPastEnd()) {
      secondsPastEnd += loopSeconds;
    } else if (!isWaiting()) {
      seconds = Math.min(seconds + loopSeconds, path.durationSeconds());
    }
  }

  private boolean isWaiting() {
    return errorMeters > WAIT_BEYOND_METERS;
  }

  private boolean isPastEnd() {
    return seconds >= path.durationSeconds();
  }

  private void updateErrors(Pose2d robot) {
    errorMeters = robot.getTranslation().getDistance(target.pose().getTranslation());
    errorRadians = target.pose().getRotation().minus(robot.getRotation()).getRadians();
  }
}
