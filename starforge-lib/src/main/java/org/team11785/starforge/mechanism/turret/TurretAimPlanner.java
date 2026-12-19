package org.team11785.starforge.mechanism.turret;

import org.team11785.starforge.mechanism.turret.io.TurretIO;

/**
 * Decides what to send a turret's IO, without a robot. A move picks the reachable turn of the goal
 * and runs the profile. A field aim converts the field direction to a turret angle, feeds the field
 * rate minus the robot's spin forward, and tracks with the position loop while the goal is within
 * the tracking window; farther away (a new target, an unwind) it runs the profile instead. A goal
 * in the dead zone gets no feedforward.
 */
public class TurretAimPlanner {
  private static final double STILL = 0.0;

  private final TurretGoalSelector selector;
  private final TurretFrame frame;
  private final double trackingWindowRadians;
  private double goalRadians;
  private double goalRateRadPerSec = STILL;
  private boolean tracking = false;

  public TurretAimPlanner(TurretConfig config) {
    selector = new TurretGoalSelector(config.cableWrap());
    frame = new TurretFrame(config.mountYawRadians());
    trackingWindowRadians = config.trackingWindowRadians();
    goalRadians = config.startingAngleRadians();
  }

  public void planMove(double turretAngleRadians, double currentRadians) {
    goalRadians = selector.select(turretAngleRadians, currentRadians);
    goalRateRadPerSec = STILL;
    tracking = false;
  }

  public void planFieldAim(
      double fieldAngleRadians,
      double fieldRateRadPerSec,
      double robotHeadingRadians,
      double robotOmegaRadPerSec,
      double currentRadians) {
    goalRadians =
        selector.select(
            frame.turretAngleFor(fieldAngleRadians, robotHeadingRadians), currentRadians);
    goalRateRadPerSec =
        selector.lastGoalReachable()
            ? frame.turretRateFor(fieldRateRadPerSec, robotOmegaRadPerSec)
            : STILL;
    tracking = Math.abs(goalRadians - currentRadians) <= trackingWindowRadians;
  }

  /** Sends the planned goal: tracking with the rate as feedforward, or a profiled move. */
  public void sendTo(TurretIO io) {
    if (tracking) {
      io.trackAngle(goalRadians, goalRateRadPerSec);
    } else {
      io.runToAngle(goalRadians);
    }
  }

  public double goalRadians() {
    return goalRadians;
  }

  public double goalRateRadPerSec() {
    return goalRateRadPerSec;
  }

  public boolean tracking() {
    return tracking;
  }

  public boolean goalReachable() {
    return selector.lastGoalReachable();
  }

  public TurretFrame frame() {
    return frame;
  }
}
