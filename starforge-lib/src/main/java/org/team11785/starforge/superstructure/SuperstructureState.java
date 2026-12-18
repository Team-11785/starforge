package org.team11785.starforge.superstructure;

/**
 * A named pose of the whole superstructure: one goal per joint, in the order the joints were given
 * to {@link StateGraphBuilder}. Robots define their own states as constants, for example {@code new
 * SuperstructureState("L4", 1.62, Math.toRadians(-48.0), 0.0)}. Two states are the same only if
 * they are the same object.
 */
public final class SuperstructureState {
  private final String name;
  private final double[] goals;

  public SuperstructureState(String name, double... goals) {
    this.name = name;
    this.goals = goals.clone();
  }

  public String name() {
    return name;
  }

  public double goal(int jointIndex) {
    return goals[jointIndex];
  }

  public int goalCount() {
    return goals.length;
  }

  @Override
  public String toString() {
    return name;
  }
}
