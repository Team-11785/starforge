package org.team11785.starforge.operator.chargedup;

import org.team11785.starforge.superstructure.SuperstructureJoint;

/** A joint that moves a fixed step per loop toward its goal. */
final class StepJoint implements SuperstructureJoint {
  private final String name;
  private final double stepPerLoop;
  private final double tolerance;
  private double position;
  private double goal = Double.NaN;

  StepJoint(String name, double startPosition, double stepPerLoop, double tolerance) {
    this.name = name;
    this.stepPerLoop = stepPerLoop;
    this.tolerance = tolerance;
    position = startPosition;
  }

  void step() {
    if (!Double.isNaN(goal)) {
      double error = goal - position;
      position += Math.copySign(Math.min(Math.abs(error), stepPerLoop), error);
    }
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public void setGoal(double newGoal) {
    goal = newGoal;
  }

  @Override
  public boolean atGoal() {
    return Math.abs(position - goal) <= tolerance;
  }

  @Override
  public double position() {
    return position;
  }

  @Override
  public double goal() {
    return goal;
  }

  @Override
  public void hold() {
    goal = position;
  }
}
