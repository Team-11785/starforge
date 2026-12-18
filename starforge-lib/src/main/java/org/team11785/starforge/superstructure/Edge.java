package org.team11785.starforge.superstructure;

/**
 * One allowed transition between two states, with its joint order resolved to indices. Its texts
 * are built once so following it allocates nothing.
 */
public final class Edge {
  private static final String ARROW = "->";
  private static final String TIMEOUT_FORMAT = "Superstructure: %s timed out; holding";

  private final int from;
  private final int to;
  private final int[][] steps;
  private final String name;
  private final String timeoutText;

  Edge(int from, int to, int[][] steps, String fromName, String toName) {
    this.from = from;
    this.to = to;
    this.steps = steps;
    name = fromName + ARROW + toName;
    timeoutText = String.format(TIMEOUT_FORMAT, name);
  }

  public int from() {
    return from;
  }

  public int to() {
    return to;
  }

  public int stepCount() {
    return steps.length;
  }

  /** Joint indices that move together in one step; do not modify. */
  int[] step(int index) {
    return steps[index];
  }

  public String name() {
    return name;
  }

  public String timeoutText() {
    return timeoutText;
  }
}
