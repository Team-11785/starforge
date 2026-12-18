package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.enable.EnableState;
import org.team11785.starforge.mechanism.enable.HoldOnEnable;

/**
 * The superstructure's logic, free of WPILib so it runs in plain tests. It follows the shortest
 * path to the requested state one edge at a time, never jumping: a new request mid-edge goes on to
 * the edge's end, or back to its start when the way back is shorter and allowed. Nothing moves
 * until every mechanism is homed; on the first enable it homes in place at the home state, and a
 * re-home first travels back to the home state. Disabled, it pauses; on an enable with no request
 * it holds, like {@link HoldOnEnable}. Call {@link #update} once per loop.
 */
public class GraphFollower {
  private static final String NOTHING = "";
  private static final String NO_PATH = "NoPath";
  private static final String TIMED_OUT = "TimedOut";
  private static final double NO_ELAPSED = 0.0;

  private final StateGraph graph;
  private final EdgeRun edgeRun;
  private final HomingSequence homing;
  private final EnableState enableState;
  private final HoldOnEnable holdOnEnable;
  private final SuperstructureAlarms alarms;
  private final int homeNode;
  private FollowerPhase phase = FollowerPhase.IDLE;
  private int currentNode;
  private int goalNode;
  private boolean replanRequested = false;
  private boolean rehomeRequested = false;
  private boolean arrived = false;
  private String blockedBy = NOTHING;
  private double nowSeconds;

  /**
   * @param home where the robot starts and where homing leaves it
   */
  public GraphFollower(
      StateGraph graph,
      SuperstructureState home,
      SafetyConstraint[] constraints,
      TransitionTiming timing,
      HomingSequence homing,
      EnableState enableState,
      SuperstructureAlarms alarms) {
    this.graph = graph;
    this.homing = homing;
    this.enableState = enableState;
    this.alarms = alarms;
    edgeRun = new EdgeRun(graph, constraints, timing);
    holdOnEnable = new HoldOnEnable(enableState);
    homeNode = graph.indexOf(home);
    currentNode = homeNode;
    goalNode = homeNode;
  }

  public void request(SuperstructureState goal) {
    goalNode = graph.indexOf(goal);
    replanRequested = true;
    holdOnEnable.commanded();
  }

  /** Travels to the home state, homes every mechanism again, then goes on to the goal. */
  public void requestRehome() {
    rehomeRequested = true;
    replanRequested = true;
    holdOnEnable.commanded();
  }

  public void update(double timeSeconds) {
    nowSeconds = timeSeconds;
    boolean holdThisLoop = holdOnEnable.shouldHold();
    if (!enableState.isEnabled()) {
      pauseWhileDisabled();
      return;
    }
    if (holdThisLoop) {
      forgetGoal();
    }
    arrived = false;
    runPhase();
    if (arrived) {
      runIdle();
    }
  }

  /** At the state, stopped there, with every mechanism homed. */
  public boolean isAt(SuperstructureState state) {
    return phase == FollowerPhase.IDLE
        && currentNode == graph.indexOf(state)
        && homing.allHomed()
        && !rehomeRequested;
  }

  public boolean isHomed() {
    return homing.allHomed() && !rehomeRequested && phase != FollowerPhase.HOMING;
  }

  public FollowerPhase phase() {
    return phase;
  }

  public boolean isMoving() {
    return phase == FollowerPhase.MOVING;
  }

  public SuperstructureState current() {
    return graph.state(currentNode);
  }

  public SuperstructureState goal() {
    return graph.state(goalNode);
  }

  /** The state the active edge leads to, or empty when not on an edge. */
  public String nextName() {
    return onEdge() ? graph.state(edgeRun.edge().to()).name() : NOTHING;
  }

  public String edgeName() {
    return onEdge() ? edgeRun.edge().name() : NOTHING;
  }

  public String graphText() {
    return graph.text();
  }

  public String pathText() {
    return graph.pathText(currentNode, routeTarget());
  }

  public double edgeElapsedSeconds() {
    return phase == FollowerPhase.MOVING ? edgeRun.elapsedSeconds(nowSeconds) : NO_ELAPSED;
  }

  /** The safety rule, homing or fault stopping progress, or empty. */
  public String blockedBy() {
    return blockedBy;
  }

  private void runPhase() {
    switch (phase) {
      case IDLE -> runIdle();
      case MOVING -> runMoving();
      case HOLDING -> runHolding();
      case HOMING -> runHoming();
    }
  }

  private void runIdle() {
    blockedBy = NOTHING;
    replanRequested = false;
    if (rehomeRequested && currentNode == homeNode) {
      rehomeRequested = false;
      homing.forgetAll();
    }
    if (homing.needsRun() && currentNode == homeNode) {
      startHoming();
      return;
    }
    if (!homing.allHomed()) {
      blockedBy = homing.blockedText();
      return;
    }
    startEdgeToward(routeTarget());
  }

  private void runMoving() {
    if (replanRequested) {
      replanFromEdge();
      return;
    }
    followEdge();
  }

  private void runHolding() {
    if (replanRequested) {
      replanFromEdge();
    }
  }

  private void runHoming() {
    blockedBy = homing.blockedText();
    if (homing.update(nowSeconds)) {
      phase = FollowerPhase.IDLE;
      currentNode = homeNode;
      arrived = true;
    }
  }

  private void startHoming() {
    phase = FollowerPhase.HOMING;
    homing.start(nowSeconds);
    blockedBy = homing.blockedText();
  }

  private void startEdgeToward(int target) {
    if (target == currentNode) {
      return;
    }
    int next = graph.nextHop(currentNode, target);
    if (next == StateGraph.UNREACHABLE) {
      blockedBy = NO_PATH;
      return;
    }
    startEdge(graph.edge(currentNode, next));
  }

  private void startEdge(Edge edge) {
    edgeRun.start(edge, nowSeconds);
    phase = FollowerPhase.MOVING;
    followEdge();
  }

  private void followEdge() {
    EdgeProgress progress = edgeRun.update(nowSeconds);
    blockedBy = edgeRun.blockedBy();
    if (progress == EdgeProgress.DONE) {
      arriveAt(edgeRun.edge().to());
    } else if (progress == EdgeProgress.TIMED_OUT) {
      holdAfterTimeout();
    }
  }

  private void arriveAt(int node) {
    currentNode = node;
    phase = FollowerPhase.IDLE;
    arrived = true;
    alarms.edgeRecovered();
  }

  private void holdAfterTimeout() {
    edgeRun.holdInPlace();
    phase = FollowerPhase.HOLDING;
    blockedBy = TIMED_OUT;
    alarms.edgeTimedOut(edgeRun.edge().timeoutText());
  }

  private void replanFromEdge() {
    replanRequested = false;
    Edge edge = edgeRun.edge();
    Edge back = graph.edge(edge.to(), edge.from());
    if (back != null && isCloser(edge.from(), edge.to(), routeTarget())) {
      startEdge(back);
    } else if (phase == FollowerPhase.HOLDING) {
      startEdge(edge);
    } else {
      followEdge();
    }
  }

  private boolean isCloser(int candidate, int other, int target) {
    return pathLength(candidate, target) < pathLength(other, target);
  }

  private int pathLength(int from, int to) {
    int distance = graph.distance(from, to);
    return distance == StateGraph.UNREACHABLE ? Integer.MAX_VALUE : distance;
  }

  private void pauseWhileDisabled() {
    if (phase == FollowerPhase.MOVING) {
      phase = FollowerPhase.HOLDING;
    } else if (phase == FollowerPhase.HOMING) {
      homing.abort();
      phase = FollowerPhase.IDLE;
    }
  }

  private void forgetGoal() {
    goalNode = currentNode;
    replanRequested = false;
    rehomeRequested = false;
  }

  private int routeTarget() {
    return rehomeRequested ? homeNode : goalNode;
  }

  private boolean onEdge() {
    return phase == FollowerPhase.MOVING || phase == FollowerPhase.HOLDING;
  }
}
