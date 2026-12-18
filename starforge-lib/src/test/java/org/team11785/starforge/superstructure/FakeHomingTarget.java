package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.homing.HomingTarget;

/**
 * A mechanism that reaches its hard stop a set number of loops after homing starts, or never. At
 * the stop it draws stall current at zero speed.
 */
final class FakeHomingTarget implements HomingTarget {
  static final int NEVER = Integer.MAX_VALUE;
  private static final double STALL_AMPS = 40.0;
  private static final double FREE_AMPS = 2.0;
  private static final double MOVING_SPEED = 0.2;
  private static final double STILL = 0.0;

  private int loopsToStop;
  private boolean driving = false;
  private int drivenLoops = 0;
  private int homingRuns = 0;
  private int zeroings = 0;

  FakeHomingTarget(int loopsToStop) {
    this.loopsToStop = loopsToStop;
  }

  void reachStopAfter(int loops) {
    loopsToStop = loops;
  }

  void step() {
    if (driving) {
      drivenLoops++;
    }
  }

  boolean isDriving() {
    return driving;
  }

  int homingRuns() {
    return homingRuns;
  }

  int zeroings() {
    return zeroings;
  }

  @Override
  public void runHomingVoltage(double volts) {
    driving = true;
    drivenLoops = 0;
    homingRuns++;
  }

  @Override
  public double statorCurrentAmps() {
    return atStop() ? STALL_AMPS : FREE_AMPS;
  }

  @Override
  public double homingSpeed() {
    return atStop() ? STILL : MOVING_SPEED;
  }

  @Override
  public void finishHoming(double stopPosition) {
    driving = false;
    zeroings++;
  }

  @Override
  public void stop() {
    driving = false;
  }

  private boolean atStop() {
    return driving && drivenLoops >= loopsToStop;
  }
}
