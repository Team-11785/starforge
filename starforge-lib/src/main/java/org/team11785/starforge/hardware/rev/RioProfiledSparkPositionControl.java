package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.model.PositionFeedforward;
import org.team11785.starforge.mechanism.sim.SetpointProfile;

/**
 * A profile the Spark cannot run itself (an exponential one: MAXMotion is trapezoidal only),
 * advanced on the Systemcore once per loop. Each loop the Spark gets the profile's position as a
 * plain position setpoint, which its PID tracks at 1 kHz, plus the library's model feedforward at
 * the profile's velocity and acceleration as the arbitrary feedforward. The setpoint moves in 20 ms
 * steps, so tracking is softer than on-Spark MAXMotion.
 */
public class RioProfiledSparkPositionControl implements SparkPositionControl {
  private final SparkSetpointSink sink;
  private final SetpointProfile profile;
  private final PositionFeedforward feedforward;
  private final double loopPeriodSeconds;
  private boolean running = false;
  private double goal = 0.0;

  public RioProfiledSparkPositionControl(
      SparkSetpointSink sink,
      SetpointProfile profile,
      PositionFeedforward feedforward,
      double loopPeriodSeconds) {
    this.sink = sink;
    this.profile = profile;
    this.feedforward = feedforward;
    this.loopPeriodSeconds = loopPeriodSeconds;
  }

  @Override
  public void moveTo(double newGoal, double measuredPosition, double measuredVelocity, int slot) {
    if (!running) {
      profile.reset(measuredPosition, measuredVelocity);
      running = true;
    }
    goal = newGoal;
    step(measuredPosition, slot);
  }

  @Override
  public void followLoop(double measuredPosition, int slot) {
    if (running) {
      step(measuredPosition, slot);
    }
  }

  @Override
  public void halt() {
    running = false;
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    profile.useConstraints(constraints);
  }

  private void step(double measuredPosition, int slot) {
    profile.advance(goal, loopPeriodSeconds);
    double volts = feedforward.output(measuredPosition, profile.velocity(), profile.acceleration());
    sink.send(profile.position(), SparkSetpointKind.POSITION, slot, volts);
  }
}
