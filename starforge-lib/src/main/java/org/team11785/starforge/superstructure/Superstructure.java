package org.team11785.starforge.superstructure;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import org.littletonrobotics.junction.Logger;

/**
 * The subsystem that moves the elevator, pivot and rollers together through a {@link StateGraph}.
 * Commands request a goal state; each loop it advances along the path through {@link GraphFollower}
 * and logs where it is. Do not also run the mechanisms' own commands while it is in use: they would
 * fight it. The graph is logged once, as Mermaid text, under {@code Superstructure/Graph}.
 */
public class Superstructure extends SubsystemBase {
  private static final String NAME = "Superstructure";
  private static final String GRAPH_KEY = NAME + "/Graph";
  private static final String CURRENT_KEY = NAME + "/Current";
  private static final String GOAL_KEY = NAME + "/Goal";
  private static final String NEXT_KEY = NAME + "/Next";
  private static final String PATH_KEY = NAME + "/Path";
  private static final String EDGE_KEY = NAME + "/Edge";
  private static final String PHASE_KEY = NAME + "/Phase";
  private static final String ELAPSED_KEY = NAME + "/EdgeElapsedSeconds";
  private static final String BLOCKED_BY_KEY = NAME + "/BlockedBy";
  private static final String HOMED_KEY = NAME + "/Homed";

  private final GraphFollower follower;
  private final String graphText;
  private boolean graphLogged = false;

  public Superstructure(GraphFollower follower) {
    super(NAME);
    this.follower = follower;
    graphText = follower.graphText();
  }

  @Override
  public void periodic() {
    follower.update(Timer.getFPGATimestamp());
    logGraphOnce();
    logState();
  }

  public void request(SuperstructureState goal) {
    follower.request(goal);
  }

  public void requestRehome() {
    follower.requestRehome();
  }

  public boolean isAt(SuperstructureState state) {
    return follower.isAt(state);
  }

  public boolean isHomed() {
    return follower.isHomed();
  }

  /** True while the superstructure is stopped at the state with every mechanism homed. */
  public Trigger atState(SuperstructureState state) {
    return new Trigger(new AtStateCondition(this, state));
  }

  private void logGraphOnce() {
    if (!graphLogged) {
      Logger.recordOutput(GRAPH_KEY, graphText);
      graphLogged = true;
    }
  }

  private void logState() {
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
