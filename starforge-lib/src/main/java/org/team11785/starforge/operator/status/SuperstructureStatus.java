package org.team11785.starforge.operator.status;

import org.team11785.starforge.superstructure.FollowerPhase;

/** What the app shows about the superstructure. */
public interface SuperstructureStatus {
  FollowerPhase phase();

  String currentStateName();

  String goalStateName();

  /** Stopped at the requested state. */
  boolean isAtGoalState();
}
