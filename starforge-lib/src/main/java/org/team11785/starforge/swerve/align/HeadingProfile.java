package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.trajectory.TrapezoidProfile;

/**
 * A trapezoid profile on the heading, with a P loop around it and the profile's velocity as
 * feedforward. Angles are unwrapped next to the setpoint, so the robot always turns the short way
 * and a goal that moves every loop (aiming at a point) works.
 */
public class HeadingProfile {
  private static final double STILL_GOAL = 0.0;

  private final TrapezoidProfile.State setpoint = new TrapezoidProfile.State();
  private final TrapezoidProfile.State goal = new TrapezoidProfile.State();
  private final double kp;
  private AlignConstraints constraints;
  private TrapezoidProfile profile;

  /**
   * @param kp rad/s per radian behind the setpoint
   */
  public HeadingProfile(double kp) {
    this.kp = kp;
  }

  public void reset(double headingRadians, double turnRateRadPerSec, AlignConstraints limits) {
    useConstraints(limits);
    setpoint.position = headingRadians;
    setpoint.velocity = clampRate(turnRateRadPerSec);
  }

  /**
   * @return the turn rate to command, in rad/s counter-clockwise
   */
  public double step(
      double dtSeconds, double headingRadians, double goalRadians, AlignConstraints limits) {
    return step(dtSeconds, headingRadians, goalRadians, STILL_GOAL, limits);
  }

  /**
   * A step toward a goal heading that is itself turning at {@code goalRateRadPerSec}, so the
   * profile arrives moving with it instead of stopping behind it.
   */
  public double step(
      double dtSeconds,
      double headingRadians,
      double goalRadians,
      double goalRateRadPerSec,
      AlignConstraints limits) {
    useConstraints(limits);
    goal.position = nearSetpoint(goalRadians);
    goal.velocity = clampRate(goalRateRadPerSec);
    TrapezoidProfile.State next = profile.calculate(dtSeconds, setpoint, goal);
    setpoint.position = next.position;
    setpoint.velocity = next.velocity;
    return setpoint.velocity + kp * (setpoint.position - nearSetpoint(headingRadians));
  }

  public TrapezoidProfile.State setpoint() {
    return setpoint;
  }

  private double nearSetpoint(double angleRadians) {
    return setpoint.position + MathUtil.angleModulus(angleRadians - setpoint.position);
  }

  private void useConstraints(AlignConstraints limits) {
    if (!limits.equals(constraints)) {
      constraints = limits;
      profile = new TrapezoidProfile(limits.angular());
    }
  }

  private double clampRate(double rateRadPerSec) {
    double max = constraints.maxAngularVelocityRadPerSec();
    return Math.max(-max, Math.min(max, rateRadPerSec));
  }
}
