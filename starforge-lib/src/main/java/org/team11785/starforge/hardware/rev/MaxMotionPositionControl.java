package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.mechanism.config.MotionConstraints;

/**
 * REV's MAXMotion: a trapezoid the Spark generates and follows in its own loop, with the Spark's
 * kS/kV/kA/kG at the profile setpoint. It is sent once; it is sent again only when the gain slot
 * changes, as a staged elevator rises. Constraints live on the Spark ({@code SparkLiveConfig}).
 */
public class MaxMotionPositionControl implements SparkPositionControl {
  private static final double NO_ARBITRARY_FEEDFORWARD = 0.0;

  private final SparkSetpointSink sink;
  private boolean running = false;
  private double goal = 0.0;
  private int activeSlot = 0;

  public MaxMotionPositionControl(SparkSetpointSink sink) {
    this.sink = sink;
  }

  @Override
  public void moveTo(double newGoal, double measuredPosition, double measuredVelocity, int slot) {
    running = true;
    goal = newGoal;
    activeSlot = slot;
    send();
  }

  @Override
  public void followLoop(double measuredPosition, int slot) {
    if (running && slot != activeSlot) {
      activeSlot = slot;
      send();
    }
  }

  @Override
  public void halt() {
    running = false;
  }

  @Override
  public void useMotion(MotionConstraints constraints) {}

  private void send() {
    sink.send(goal, SparkSetpointKind.MAXMOTION_POSITION, activeSlot, NO_ARBITRARY_FEEDFORWARD);
  }
}
