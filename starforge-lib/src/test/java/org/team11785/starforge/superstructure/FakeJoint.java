package org.team11785.starforge.superstructure;

/** A joint that moves a fixed distance per loop toward its goal; a test can jam it. */
final class FakeJoint implements SuperstructureJoint {
  private static final double STOPPED = 0.0;

  private final String name;
  private final double tolerance;
  private double speedPerLoop;
  private double position;
  private double goal = Double.NaN;
  private int goalsSet = 0;

  FakeJoint(String name, double startPosition, double speedPerLoop, double tolerance) {
    this.name = name;
    this.tolerance = tolerance;
    this.speedPerLoop = speedPerLoop;
    position = startPosition;
  }

  void step() {
    if (Double.isNaN(goal)) {
      return;
    }
    double error = goal - position;
    position += Math.copySign(Math.min(Math.abs(error), speedPerLoop), error);
  }

  void jam() {
    speedPerLoop = STOPPED;
  }

  void free(double newSpeedPerLoop) {
    speedPerLoop = newSpeedPerLoop;
  }

  int goalsSet() {
    return goalsSet;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public void setGoal(double newGoal) {
    goal = newGoal;
    goalsSet++;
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
    setGoal(position);
  }
}
