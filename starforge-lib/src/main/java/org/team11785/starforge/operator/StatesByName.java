package org.team11785.starforge.operator;

import java.util.HashMap;
import java.util.Map;
import org.team11785.starforge.superstructure.StateGraph;
import org.team11785.starforge.superstructure.SuperstructureState;

/** The superstructure's states looked up by the names a {@link TargetGrid} uses. */
public final class StatesByName {
  private final Map<String, SuperstructureState> states = new HashMap<>();

  public StatesByName(StateGraph graph) {
    for (int index = 0; index < graph.stateCount(); index++) {
      states.put(graph.state(index).name(), graph.state(index));
    }
  }

  public boolean contains(String name) {
    return states.containsKey(name);
  }

  /** The state with that name; throws when the graph has none. */
  public SuperstructureState state(String name) {
    SuperstructureState state = states.get(name);
    if (state == null) {
      throw new IllegalArgumentException("the superstructure has no state named " + name);
    }
    return state;
  }

  /** Throws unless every target's state is in the graph: call it once at startup. */
  public void requireEveryTargetState(TargetGrid grid) {
    for (OperatorTarget target : grid.targets()) {
      state(target.stateName());
    }
  }
}
