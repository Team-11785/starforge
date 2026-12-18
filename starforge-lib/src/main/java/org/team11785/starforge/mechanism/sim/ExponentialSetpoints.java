package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;

/**
 * Motion Magic Expo: the fastest move the kV/kA model allows with the given voltage headroom. The
 * math is WPILib's {@code ExponentialProfile.calculate} toward a resting goal, kept in fields so a
 * step allocates nothing. It reads kV and kA from the live gains, so tuning them reshapes the
 * profile. The cruise-velocity cap is not modeled.
 */
public class ExponentialSetpoints implements SetpointProfile {
  private static final double GOAL_VELOCITY = 0.0;
  private static final double EPSILON = 1e-9;

  private final LiveGains gains;
  private final double maxInput;
  private double modelA;
  private double modelB;
  private double position = 0.0;
  private double velocity = 0.0;
  private double acceleration = 0.0;

  public ExponentialSetpoints(LiveGains gains, double maxVolts) {
    this.gains = gains;
    this.maxInput = maxVolts;
  }

  @Override
  public void useConstraints(MotionConstraints constraints) {}

  @Override
  public void reset(double newPosition, double newVelocity) {
    position = newPosition;
    velocity = newVelocity;
    acceleration = 0.0;
  }

  @Override
  public void advance(double goalPosition, double dtSeconds) {
    MechanismGains current = gains.current();
    modelA = -current.kV() / current.kA();
    modelB = 1.0 / current.kA();
    double startVelocity = velocity;
    calculate(dtSeconds, position, velocity, goalPosition);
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

  private void calculate(double t, double x0, double v0, double xf) {
    double u = shouldFlipInput(x0, v0, xf) ? -maxInput : maxInput;
    boolean atGoal = x0 == xf && v0 == GOAL_VELOCITY;
    double inflectionVelocity = atGoal ? v0 : inflectionVelocity(u, x0, v0, xf);
    double inflectionPosition =
        atGoal ? x0 : distanceFromVelocity(inflectionVelocity, -u, xf, GOAL_VELOCITY);
    double inflectionTime = forwardTime(u, x0, v0, inflectionPosition, inflectionVelocity);
    double totalTime = inflectionTime - timeFromVelocity(inflectionVelocity, -u, GOAL_VELOCITY);
    if (t < inflectionTime) {
      position = distanceFromTime(t, u, x0, v0);
      velocity = velocityFromTime(t, u, v0);
    } else if (t < totalTime) {
      position = distanceFromTime(t - totalTime, -u, xf, GOAL_VELOCITY);
      velocity = velocityFromTime(t - totalTime, -u, GOAL_VELOCITY);
    } else {
      position = xf;
      velocity = GOAL_VELOCITY;
    }
  }

  private double maxVelocity() {
    return -maxInput * modelB / modelA;
  }

  private double forwardTime(double u, double x0, double v0, double xi, double vi) {
    double maxVelocity = maxVelocity();
    if (Math.abs(Math.signum(u) * maxVelocity - vi) >= EPSILON) {
      return timeFromVelocity(vi, u, v0);
    }
    if (Math.abs(v0 - vi) < EPSILON) {
      return Math.signum(u) * (xi - x0) / maxVelocity;
    }
    double nudge =
        Math.abs(v0) > maxVelocity ? Math.signum(u) * EPSILON : -Math.signum(u) * EPSILON;
    double solvableVelocity = vi + nudge;
    double timeToSolvable = timeFromVelocity(solvableVelocity, u, v0);
    double positionAtSolvable = distanceFromVelocity(solvableVelocity, u, x0, v0);
    return timeToSolvable + Math.signum(u) * (xi - positionAtSolvable) / maxVelocity;
  }

  private double distanceFromTime(double t, double u, double x0, double v0) {
    return x0
        + (-modelB * u * t + (v0 + modelB * u / modelA) * (Math.exp(modelA * t) - 1)) / modelA;
  }

  private double velocityFromTime(double t, double u, double v0) {
    return (v0 + modelB * u / modelA) * Math.exp(modelA * t) - modelB * u / modelA;
  }

  private double timeFromVelocity(double v, double u, double v0) {
    return Math.log((modelA * v + modelB * u) / (modelA * v0 + modelB * u)) / modelA;
  }

  private double distanceFromVelocity(double v, double u, double x0, double v0) {
    return x0
        + (v - v0) / modelA
        - modelB
            * u
            / (modelA * modelA)
            * Math.log((modelA * v + modelB * u) / (modelA * v0 + modelB * u));
  }

  private double inflectionVelocity(double u, double x0, double v0, double xf) {
    double scalar = (modelA * v0 + modelB * u) * (modelA * GOAL_VELOCITY - modelB * u);
    double power = -modelA / modelB / u * (modelA * (xf - x0) - (GOAL_VELOCITY - v0));
    double c = modelB * modelB * u * u + scalar * Math.exp(power);
    if (-EPSILON < c && c < 0) {
      return 0.0;
    }
    return Math.signum(u) * Math.sqrt(c / (modelA * modelA));
  }

  private boolean shouldFlipInput(double x0, double v0, double xf) {
    double maxVelocity = maxVelocity();
    double forward = distanceFromVelocity(GOAL_VELOCITY, maxInput, x0, v0);
    double reverse = distanceFromVelocity(GOAL_VELOCITY, -maxInput, x0, v0);
    if (v0 >= maxVelocity) {
      return xf < reverse;
    }
    if (v0 <= -maxVelocity) {
      return xf < forward;
    }
    boolean movingForward = v0 >= 0;
    boolean pastForward = xf >= forward;
    boolean pastReverse = xf >= reverse;
    return (movingForward && !pastReverse) || !pastForward;
  }
}
