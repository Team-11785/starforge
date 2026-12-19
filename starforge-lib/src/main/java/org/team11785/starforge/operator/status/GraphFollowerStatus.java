package org.team11785.starforge.operator.status;

import org.team11785.starforge.superstructure.FollowerPhase;
import org.team11785.starforge.superstructure.GraphFollower;

/** A {@link GraphFollower} directly: for tests and robots that drive the follower themselves. */
public class GraphFollowerStatus implements SuperstructureStatus {
  private final GraphFollower follower;

  public GraphFollowerStatus(GraphFollower follower) {
    this.follower = follower;
  }

  @Override
  public FollowerPhase phase() {
    return follower.phase();
  }

  @Override
  public String currentStateName() {
    return follower.current().name();
  }

  @Override
  public String goalStateName() {
    return follower.goal().name();
  }

  @Override
  public boolean isAtGoalState() {
    return follower.isAt(follower.goal());
  }
}
