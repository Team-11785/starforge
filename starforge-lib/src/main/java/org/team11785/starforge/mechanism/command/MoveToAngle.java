package org.team11785.starforge.mechanism.command;

import org.team11785.starforge.mechanism.pivot.PivotArm;
import org.wpilib.command2.Command;

/** Moves the pivot to an angle and finishes there; the pivot keeps holding it. */
public class MoveToAngle extends Command {
  private final PivotArm pivot;
  private final double angleRadians;

  public MoveToAngle(PivotArm pivot, double angleRadians) {
    this.pivot = pivot;
    this.angleRadians = angleRadians;
    addRequirements(pivot);
  }

  @Override
  public void initialize() {
    pivot.setGoalAngle(angleRadians);
  }

  @Override
  public boolean isFinished() {
    return pivot.atGoal();
  }
}
