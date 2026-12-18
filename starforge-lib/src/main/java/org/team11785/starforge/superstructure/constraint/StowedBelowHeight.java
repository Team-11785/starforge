package org.team11785.starforge.superstructure.constraint;

import org.team11785.starforge.superstructure.SafetyConstraint;
import org.team11785.starforge.superstructure.SuperstructureJoint;

/**
 * Below a height, the pivot must be stowed: the elevator may not go below it unless the pivot is
 * (and stays) within tolerance of its stowed angle, and the pivot may not leave stowed while the
 * elevator is, or is heading, below it.
 */
public class StowedBelowHeight implements SafetyConstraint {
  private final String name;
  private final SuperstructureJoint elevator;
  private final double heightMeters;
  private final SuperstructureJoint pivot;
  private final double stowedRadians;
  private final double toleranceRadians;

  public StowedBelowHeight(
      String name,
      SuperstructureJoint elevator,
      double heightMeters,
      SuperstructureJoint pivot,
      double stowedRadians,
      double toleranceRadians) {
    this.name = name;
    this.elevator = elevator;
    this.heightMeters = heightMeters;
    this.pivot = pivot;
    this.stowedRadians = stowedRadians;
    this.toleranceRadians = toleranceRadians;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public boolean blocks(SuperstructureJoint moving, double goal) {
    if (moving == elevator) {
      return goal < heightMeters && !pivotStaysStowed();
    }
    if (moving == pivot) {
      return JointSpan.lowest(elevator) < heightMeters && !isStowed(goal);
    }
    return false;
  }

  private boolean pivotStaysStowed() {
    return isStowed(JointSpan.lowest(pivot)) && isStowed(JointSpan.highest(pivot));
  }

  private boolean isStowed(double angleRadians) {
    return Math.abs(angleRadians - stowedRadians) <= toleranceRadians;
  }
}
