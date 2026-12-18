package org.team11785.starforge.superstructure;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * The superstructure's states and the transitions allowed between them. Shortest paths, path texts
 * and the graph's text are all computed here, once, so following the graph allocates nothing. Build
 * one with {@link StateGraphBuilder}.
 */
public final class StateGraph {
  /** What {@link #nextHop} and {@link #distance} return when there is no path. */
  public static final int UNREACHABLE = ShortestPaths.UNREACHABLE;

  private static final String PATH_SEPARATOR = ">";
  private static final String NO_PATH = "";

  private final SuperstructureJoint[] joints;
  private final SuperstructureState[] states;
  private final Edge[][] edgeBetween;
  private final ShortestPaths paths;
  private final String[][] pathTexts;
  private final Map<SuperstructureState, Integer> indexByState = new IdentityHashMap<>();
  private final String text;

  StateGraph(SuperstructureJoint[] joints, SuperstructureState[] states, Edge[][] edgeBetween) {
    this.joints = joints;
    this.states = states;
    this.edgeBetween = edgeBetween;
    paths = new ShortestPaths(edgeBetween);
    for (int i = 0; i < states.length; i++) {
      indexByState.put(states[i], i);
    }
    pathTexts = buildPathTexts();
    text = GraphText.mermaid(states, edgeBetween);
  }

  public int stateCount() {
    return states.length;
  }

  public SuperstructureState state(int index) {
    return states[index];
  }

  /** The state's index; throws if the state is not in this graph. */
  public int indexOf(SuperstructureState state) {
    Integer index = indexByState.get(state);
    if (index == null) {
      throw new IllegalArgumentException(state.name() + " is not in the graph");
    }
    return index;
  }

  public int jointCount() {
    return joints.length;
  }

  public SuperstructureJoint joint(int index) {
    return joints[index];
  }

  /** The next state on the shortest path, {@code to} itself when already there. */
  public int nextHop(int from, int to) {
    return paths.nextHop(from, to);
  }

  /** How many edges the shortest path has. */
  public int distance(int from, int to) {
    return paths.distance(from, to);
  }

  /** The edge between two states, or null when the graph does not allow that transition. */
  public Edge edge(int from, int to) {
    return edgeBetween[from][to];
  }

  /** The shortest path's state names joined by {@code >}, empty when there is none. */
  public String pathText(int from, int to) {
    return pathTexts[from][to];
  }

  /** The graph as a Mermaid flowchart, for AdvantageScope or the Book. */
  public String text() {
    return text;
  }

  private String[][] buildPathTexts() {
    String[][] texts = new String[states.length][states.length];
    for (int from = 0; from < states.length; from++) {
      for (int to = 0; to < states.length; to++) {
        texts[from][to] = describePath(from, to);
      }
    }
    return texts;
  }

  private String describePath(int from, int to) {
    if (paths.distance(from, to) == UNREACHABLE) {
      return NO_PATH;
    }
    StringBuilder path = new StringBuilder(states[from].name());
    int node = from;
    while (node != to) {
      node = paths.nextHop(node, to);
      path.append(PATH_SEPARATOR).append(states[node].name());
    }
    return path.toString();
  }
}
