package org.team11785.starforge.operator.status;

import org.team11785.starforge.operator.FilledTargets;
import org.team11785.starforge.operator.OperatorSelection;
import org.team11785.starforge.superstructure.AtGoal;

/**
 * Status sources with a quiet robot (nothing held, no match, no errors) around the parts a test
 * drives.
 */
public final class FakeStatusSources {
  private FakeStatusSources() {}

  public static OperatorStatusSources of(
      OperatorSelection selection,
      FilledTargets filled,
      SuperstructureStatus superstructure,
      AtGoal aligned) {
    FakeRobotState robot = new FakeRobotState();
    return new OperatorStatusSources(
        selection, filled, robot, superstructure, aligned, robot, robot);
  }
}
