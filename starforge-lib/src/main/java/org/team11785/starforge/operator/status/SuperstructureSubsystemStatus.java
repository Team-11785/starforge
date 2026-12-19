package org.team11785.starforge.operator.status;

import org.team11785.starforge.superstructure.FollowerPhase;
import org.team11785.starforge.superstructure.Superstructure;

/** The robot's {@link Superstructure} subsystem through its public accessors. */
public class SuperstructureSubsystemStatus implements SuperstructureStatus {
  private final Superstructure superstructure;

  public SuperstructureSubsystemStatus(Superstructure superstructure) {
    this.superstructure = superstructure;
  }

  @Override
  public FollowerPhase phase() {
    return superstructure.phase();
  }

  @Override
  public String currentStateName() {
    return superstructure.currentState().name();
  }

  @Override
  public String goalStateName() {
    return superstructure.goalState().name();
  }

  @Override
  public boolean isAtGoalState() {
    return superstructure.isAt(superstructure.goalState());
  }
}
