package org.team11785.starforge.superstructure;

/**
 * A joint whose position comes from a recording, as a mechanism's position comes from the log in
 * replay. Goals are kept and judged like {@link FakeJoint}'s, as the mechanism's own goal and
 * at-goal check run again in replay.
 */
final class TapedJoint implements SuperstructureJoint {
  private final String name;
  private final double tolerance;
  private final double[] positions;
  private int loop = 0;
  private double goal = Double.NaN;

  TapedJoint(String name, double tolerance, double[] positions) {
    this.name = name;
    this.tolerance = tolerance;
    this.positions = positions.clone();
  }

  void seek(int newLoop) {
    loop = newLoop;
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
    return Math.abs(position() - goal) <= tolerance;
  }

  @Override
  public double position() {
    return positions[loop];
  }

  @Override
  public double goal() {
    return goal;
  }

  @Override
  public void hold() {
    setGoal(position());
  }
}
