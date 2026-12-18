package org.team11785.starforge.superstructure;

import org.littletonrobotics.junction.Logger;

/**
 * Logs the superstructure under {@code Superstructure/}: the graph once as Mermaid text, then every
 * loop where it is, where it is going and what is stopping it. Every value comes from the follower,
 * so replay reproduces it as long as the follower runs on replayed time.
 */
public class AdvantageKitSuperstructureRecorder implements SuperstructureRecorder {
  public static final String PREFIX = "Superstructure/";

  private static final String GRAPH_KEY = PREFIX + "Graph";
  private static final String CURRENT_KEY = PREFIX + "Current";
  private static final String GOAL_KEY = PREFIX + "Goal";
  private static final String NEXT_KEY = PREFIX + "Next";
  private static final String PATH_KEY = PREFIX + "Path";
  private static final String EDGE_KEY = PREFIX + "Edge";
  private static final String PHASE_KEY = PREFIX + "Phase";
  private static final String ELAPSED_KEY = PREFIX + "EdgeElapsedSeconds";
  private static final String BLOCKED_BY_KEY = PREFIX + "BlockedBy";
  private static final String HOMED_KEY = PREFIX + "Homed";

  private boolean graphLogged = false;

  @Override
  public void record(GraphFollower follower) {
    recordGraphOnce(follower);
    recordState(follower);
  }

  private void recordGraphOnce(GraphFollower follower) {
    if (!graphLogged) {
      Logger.recordOutput(GRAPH_KEY, follower.graphText());
      graphLogged = true;
    }
  }

  private static void recordState(GraphFollower follower) {
    Logger.recordOutput(CURRENT_KEY, follower.current().name());
    Logger.recordOutput(GOAL_KEY, follower.goal().name());
    Logger.recordOutput(NEXT_KEY, follower.nextName());
    Logger.recordOutput(PATH_KEY, follower.pathText());
    Logger.recordOutput(EDGE_KEY, follower.edgeName());
    Logger.recordOutput(PHASE_KEY, follower.phase().name());
    Logger.recordOutput(ELAPSED_KEY, follower.edgeElapsedSeconds());
    Logger.recordOutput(BLOCKED_BY_KEY, follower.blockedBy());
    Logger.recordOutput(HOMED_KEY, follower.isHomed());
  }
}
