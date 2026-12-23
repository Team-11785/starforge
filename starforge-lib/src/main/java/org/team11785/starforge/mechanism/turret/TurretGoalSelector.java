package org.team11785.starforge.mechanism.turret;

import org.team11785.starforge.mechanism.config.SoftLimits;
import org.wpilib.math.util.MathUtil;

/**
 * Picks which turn of a goal angle to drive to. The same direction is reachable at every goal + 2πk
 * inside the cable wrap; the nearest one to where the turret is now wins, so it turns the short way
 * unless that would cross a limit, and then it unwinds the long way. A goal in the dead zone of a
 * wrap shorter than 2π goes to the nearer end.
 */
public class TurretGoalSelector {
  private static final double FULL_TURN = 2.0 * Math.PI;

  private final SoftLimits cableWrap;
  private boolean lastGoalReachable = true;

  public TurretGoalSelector(SoftLimits cableWrap) {
    this.cableWrap = cableWrap;
  }

  /**
   * @param goalRadians any turn of the wanted direction
   * @param currentRadians where the turret is now, inside the cable wrap
   * @return the turret angle to drive to, inside the cable wrap
   */
  public double select(double goalRadians, double currentRadians) {
    double shortWay = currentRadians + MathUtil.angleModulus(goalRadians - currentRadians);
    double longWay = shortWay - Math.copySign(FULL_TURN, shortWay - currentRadians);
    lastGoalReachable = true;
    if (withinWrap(shortWay)) {
      return shortWay;
    }
    if (withinWrap(longWay)) {
      return longWay;
    }
    lastGoalReachable = false;
    return nearerEnd(goalRadians);
  }

  /** False when the last goal was in the dead zone and the turret was sent to a limit instead. */
  public boolean lastGoalReachable() {
    return lastGoalReachable;
  }

  private boolean withinWrap(double angleRadians) {
    return angleRadians >= cableWrap.minimum() && angleRadians <= cableWrap.maximum();
  }

  private double nearerEnd(double goalRadians) {
    double toMinimum = Math.abs(MathUtil.angleModulus(goalRadians - cableWrap.minimum()));
    double toMaximum = Math.abs(MathUtil.angleModulus(goalRadians - cableWrap.maximum()));
    return toMinimum <= toMaximum ? cableWrap.minimum() : cableWrap.maximum();
  }
}
