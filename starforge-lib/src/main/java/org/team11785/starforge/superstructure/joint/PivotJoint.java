package org.team11785.starforge.superstructure.joint;

import org.team11785.starforge.mechanism.pivot.PivotArm;
import org.team11785.starforge.superstructure.SuperstructureJoint;

/** A {@link PivotArm} as a superstructure joint; goals are angles in radians. */
public class PivotJoint implements SuperstructureJoint {
  private final PivotArm pivot;

  public PivotJoint(PivotArm pivot) {
    this.pivot = pivot;
  }

  @Override
  public String name() {
    return pivot.getName();
  }

  @Override
  public void setGoal(double angleRadians) {
    pivot.setGoalAngle(angleRadians);
  }

  @Override
  public boolean atGoal() {
    return pivot.atGoal();
  }

  @Override
  public double position() {
    return pivot.angleRadians();
  }

  @Override
  public double goal() {
    return pivot.goalRadians();
  }

  @Override
  public void hold() {
    pivot.setGoalAngle(pivot.angleRadians());
  }
}
