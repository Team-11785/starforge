package org.team11785.starforge.motion;

/**
 * The fastest move to a goal position and velocity under a speed and an acceleration limit. The
 * setpoint never jumps: one that is already too fast to stop at the goal brakes past it and comes
 * back, as a real mechanism must. A start or goal speed above the limit is clamped to it.
 */
public class TrapezoidMotion {
  private static final double HALF = 0.5;
  private static final double FORWARD = 1.0;
  private static final double BACKWARD = -1.0;

  private double maxVelocity;
  private double maxAcceleration;

  public TrapezoidMotion(double maxVelocity, double maxAcceleration) {
    useLimits(maxVelocity, maxAcceleration);
  }

  public void useLimits(double newMaxVelocity, double newMaxAcceleration) {
    maxVelocity = newMaxVelocity;
    maxAcceleration = newMaxAcceleration;
  }

  /** Moves the setpoint {@code dtSeconds} along the profile toward the goal. */
  public void step(
      ProfileState setpoint, double goalPosition, double goalVelocity, double dtSeconds) {
    double startVelocity = clampVelocity(setpoint.velocity);
    double endVelocity = clampVelocity(goalVelocity);
    double distance = goalPosition - setpoint.position;
    double direction = firstPushDirection(distance, startVelocity, endVelocity);
    double v0 = startVelocity * direction;
    double v1 = endVelocity * direction;
    double forwardDistance = distance * direction;

    double peak = peakVelocity(forwardDistance, v0, v1);
    double speedUpSeconds = (peak - v0) / maxAcceleration;
    double cruiseSeconds = cruiseSeconds(forwardDistance, v0, v1, peak);
    double slowDownSeconds = (peak - v1) / maxAcceleration;

    if (dtSeconds < speedUpSeconds) {
      double velocity = v0 + maxAcceleration * dtSeconds;
      double travelled = (v0 + velocity) * HALF * dtSeconds;
      setpoint.set(setpoint.position + direction * travelled, direction * velocity);
    } else if (dtSeconds < speedUpSeconds + cruiseSeconds) {
      double travelled = (v0 + peak) * HALF * speedUpSeconds + peak * (dtSeconds - speedUpSeconds);
      setpoint.set(setpoint.position + direction * travelled, direction * peak);
    } else {
      finish(
          setpoint,
          goalPosition,
          endVelocity,
          direction,
          speedUpSeconds + cruiseSeconds + slowDownSeconds - dtSeconds);
    }
  }

  /** Works back from the goal through the last, slowing-down part of the profile. */
  private void finish(
      ProfileState setpoint,
      double goalPosition,
      double endVelocity,
      double direction,
      double secondsLeft) {
    if (secondsLeft <= 0.0) {
      setpoint.set(goalPosition - endVelocity * secondsLeft, endVelocity);
      return;
    }
    double velocity = endVelocity + direction * maxAcceleration * secondsLeft;
    double remaining = (velocity + endVelocity) * HALF * secondsLeft;
    setpoint.set(goalPosition - remaining, velocity);
  }

  /**
   * Which way to push first: forward when changing straight from the start to the end velocity
   * would stop short of the goal, backward when it would run past it.
   */
  private double firstPushDirection(double distance, double startVelocity, double endVelocity) {
    double velocityChangeSeconds = Math.abs(endVelocity - startVelocity) / maxAcceleration;
    double directDistance = (startVelocity + endVelocity) * HALF * velocityChangeSeconds;
    return distance >= directDistance ? FORWARD : BACKWARD;
  }

  private double peakVelocity(double distance, double v0, double v1) {
    double peakSquared = maxAcceleration * distance + (v0 * v0 + v1 * v1) * HALF;
    double unlimitedPeak = Math.sqrt(Math.max(0.0, peakSquared));
    return Math.min(maxVelocity, Math.max(unlimitedPeak, Math.max(v0, v1)));
  }

  private double cruiseSeconds(double distance, double v0, double v1, double peak) {
    double rampDistance = (peak * peak - v0 * v0 + peak * peak - v1 * v1) * HALF / maxAcceleration;
    return peak <= 0.0 ? 0.0 : Math.max(0.0, (distance - rampDistance) / peak);
  }

  private double clampVelocity(double velocity) {
    return Math.max(-maxVelocity, Math.min(maxVelocity, velocity));
  }
}
