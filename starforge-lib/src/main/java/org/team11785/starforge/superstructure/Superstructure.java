package org.team11785.starforge.superstructure;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import org.team11785.starforge.diagnostics.MicrosecondClock;
import org.team11785.starforge.diagnostics.ReplayedClock;

/**
 * The subsystem that moves the elevator, pivot and rollers together through a {@link StateGraph}.
 * Commands request a goal state; each loop it advances along the path through {@link GraphFollower}
 * on replayed time and logs where it is. Do not also run the mechanisms' own commands while it is
 * in use: they would fight it. The graph is logged once, as Mermaid text, under {@code
 * Superstructure/Graph}.
 */
public class Superstructure extends SubsystemBase {
  private static final String NAME = "Superstructure";

  private final GraphFollower follower;
  private final SuperstructureCycle cycle;

  /** On AdvantageKit's replayed loop time, logging under {@code Superstructure/}. */
  public Superstructure(GraphFollower follower) {
    this(follower, new ReplayedClock());
  }

  public Superstructure(GraphFollower follower, MicrosecondClock clock) {
    this(follower, clock, new AdvantageKitSuperstructureRecorder());
  }

  public Superstructure(
      GraphFollower follower, MicrosecondClock clock, SuperstructureRecorder recorder) {
    super(NAME);
    this.follower = follower;
    cycle = new SuperstructureCycle(follower, clock, recorder);
  }

  @Override
  public void periodic() {
    cycle.run();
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

  public FollowerPhase phase() {
    return follower.phase();
  }

  /** True while following an edge. */
  public boolean isMoving() {
    return follower.isMoving();
  }

  /** The last state it was safely at. */
  public SuperstructureState currentState() {
    return follower.current();
  }

  public SuperstructureState goalState() {
    return follower.goal();
  }

  /** True while the superstructure is stopped at the state with every mechanism homed. */
  public Trigger atState(SuperstructureState state) {
    return new Trigger(new AtStateCondition(this, state));
  }
}
