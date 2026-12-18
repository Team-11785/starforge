package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.trajectory.TrapezoidProfile;

/** Speed and acceleration limits for one alignment, in meters and radians. */
public record AlignConstraints(
    double maxLinearVelocityMetersPerSec,
    double maxLinearAccelerationMetersPerSecSq,
    double maxAngularVelocityRadPerSec,
    double maxAngularAccelerationRadPerSecSq) {
  private static final double SLOW_LINEAR_VELOCITY = 1.0;
  private static final double SLOW_LINEAR_ACCELERATION = 1.5;
  private static final double SLOW_ANGULAR_VELOCITY = Math.PI;
  private static final double SLOW_ANGULAR_ACCELERATION = 2.0 * Math.PI;
  private static final double FAST_LINEAR_VELOCITY = 3.5;
  private static final double FAST_LINEAR_ACCELERATION = 4.0;
  private static final double FAST_ANGULAR_VELOCITY = 2.0 * Math.PI;
  private static final double FAST_ANGULAR_ACCELERATION = 4.0 * Math.PI;

  /** Gentle: for the last half meter into a scoring spot, or a robot with a tall elevator up. */
  public static AlignConstraints slow() {
    return new AlignConstraints(
        SLOW_LINEAR_VELOCITY,
        SLOW_LINEAR_ACCELERATION,
        SLOW_ANGULAR_VELOCITY,
        SLOW_ANGULAR_ACCELERATION);
  }

  /** Brisk: crossing the field to a goal with the mechanisms stowed. */
  public static AlignConstraints fast() {
    return new AlignConstraints(
        FAST_LINEAR_VELOCITY,
        FAST_LINEAR_ACCELERATION,
        FAST_ANGULAR_VELOCITY,
        FAST_ANGULAR_ACCELERATION);
  }

  public TrapezoidProfile.Constraints linear() {
    return new TrapezoidProfile.Constraints(
        maxLinearVelocityMetersPerSec, maxLinearAccelerationMetersPerSecSq);
  }

  public TrapezoidProfile.Constraints angular() {
    return new TrapezoidProfile.Constraints(
        maxAngularVelocityRadPerSec, maxAngularAccelerationRadPerSecSq);
  }
}
