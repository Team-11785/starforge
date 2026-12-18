package org.team11785.starforge.superstructure;

/** Writes a state graph as a Mermaid flowchart: one line per state, then one per edge. */
final class GraphText {
  private static final String HEADER = "flowchart LR\n";
  private static final String INDENT = "  ";
  private static final String EDGE_ARROW = " --> ";
  private static final String NEW_LINE = "\n";

  private GraphText() {}

  static String mermaid(SuperstructureState[] states, Edge[][] edgeBetween) {
    StringBuilder text = new StringBuilder(HEADER);
    for (SuperstructureState state : states) {
      text.append(INDENT).append(state.name()).append(NEW_LINE);
    }
    for (int from = 0; from < states.length; from++) {
      appendEdgesFrom(text, from, states, edgeBetween);
    }
    return text.toString();
  }

  private static void appendEdgesFrom(
      StringBuilder text, int from, SuperstructureState[] states, Edge[][] edgeBetween) {
    for (int to = 0; to < states.length; to++) {
      if (edgeBetween[from][to] != null) {
        text.append(INDENT)
            .append(states[from].name())
            .append(EDGE_ARROW)
            .append(states[to].name())
            .append(NEW_LINE);
      }
    }
  }
}
