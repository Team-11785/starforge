package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.MotionConstraints;

/**
 * Motion Magic's trapezoid, regenerated from the last setpoint every step as the Talon does. The
 * math is WPILib's {@code TrapezoidProfile.calculate} with a goal velocity of zero, kept in fields
 * so a step allocates nothing.
 */
public class TrapezoidSetpoints implements SetpointProfile {
  private static final double HALF = 0.5;
  private static final double FORWARD = 1.0;
  private static final double BACKWARD = -1.0;

  private double maxVelocity;
  private double maxAcceleration;
  private double position = 0.0;
  private double velocity = 0.0;
  private double acceleration = 0.0;

  public TrapezoidSetpoints(MotionConstraints constraints) {
    useConstraints(constraints);
  }

  @Override
  public void useConstraints(MotionConstraints constraints) {
    maxVelocity = constraints.cruiseVelocity();
    maxAcceleration = constraints.acceleration();
  }

  @Override
  public void reset(double newPosition, double newVelocity) {
    position = newPosition;
    velocity = newVelocity;
    acceleration = 0.0;
  }

  @Override
  public void advance(double goalPosition, double dtSeconds) {
    double direction = position > goalPosition ? BACKWARD : FORWARD;
    double startVelocity = velocity;
    advanceForward(position * direction, velocity * direction, goalPosition * direction, dtSeconds);
    position *= direction;
    velocity *= direction;
    acceleration = (velocity - startVelocity) / dtSeconds;
  }

  @Override
  public double position() {
    return position;
  }

  @Override
  public double velocity() {
    return velocity;
  }

  @Override
  public double acceleration() {
    return acceleration;
  }

  private void advanceForward(double start, double startVelocity, double goal, double t) {
    double v0 =
        Math.abs(startVelocity) > maxVelocity
            ? Math.copySign(maxVelocity, startVelocity)
            : startVelocity;
    double cutoffBegin = v0 / maxAcceleration;
    double fullTrapezoidDistance =
        cutoffBegin * cutoffBegin * maxAcceleration * HALF + goal - start;
    double accelerationTime = maxVelocity / maxAcceleration;
    double fullSpeedDistance =
        fullTrapezoidDistance - accelerationTime * accelerationTime * maxAcceleration;
    if (fullSpeedDistance < 0.0) {
      accelerationTime = Math.sqrt(fullTrapezoidDistance / maxAcceleration);
      fullSpeedDistance = 0.0;
    }
    double endAcceleration = accelerationTime - cutoffBegin;
    double endFullSpeed = endAcceleration + fullSpeedDistance / maxVelocity;
    double endDeceleration = endFullSpeed + accelerationTime;
    sample(start, v0, goal, t, endAcceleration, endFullSpeed, endDeceleration);
  }

  private void sample(
      double start,
      double v0,
      double goal,
      double t,
      double endAcceleration,
      double endFullSpeed,
      double endDeceleration) {
    if (t < endAcceleration) {
      velocity = v0 + t * maxAcceleration;
      position = start + (v0 + t * maxAcceleration * HALF) * t;
    } else if (t < endFullSpeed) {
      velocity = maxVelocity;
      position =
          start
              + (v0 + endAcceleration * maxAcceleration * HALF) * endAcceleration
              + maxVelocity * (t - endAcceleration);
    } else if (t <= endDeceleration) {
      double timeLeft = endDeceleration - t;
      velocity = timeLeft * maxAcceleration;
      position = goal - timeLeft * maxAcceleration * HALF * timeLeft;
    } else {
      velocity = 0.0;
      position = goal;
    }
  }
}
