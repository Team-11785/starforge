package org.team11785.starforge.aiming.adapter;

import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.mechanism.flywheel.Flywheel;
import org.team11785.starforge.mechanism.pivot.PivotArm;

/** Sends the shot's speed to the flywheel and its launch angle to the hood (a pivot). */
public class ShooterSpinUp {
  private final Flywheel flywheel;
  private final PivotArm hood;

  public ShooterSpinUp(Flywheel flywheel, PivotArm hood) {
    this.flywheel = flywheel;
    this.hood = hood;
  }

  public void apply(MovingShotSolution solution) {
    flywheel.setGoalVelocity(solution.flywheelRadiansPerSecond());
    hood.setGoalAngle(solution.hoodRadians());
  }
}
