package org.team11785.starforge.superstructure;

/**
 * One mechanism as the superstructure sees it: a goal to set, whether it is there, where it is now
 * and how to stop where it is. Adapters in {@code superstructure.joint} wrap the library's
 * elevator, pivot and roller.
 */
public interface SuperstructureJoint extends GoalSettable, AtGoal {
  String name();

  double position();

  /** The last goal given, or NaN when it has none (open loop, stopped or never commanded). */
  double goal();

  /** Stops moving and holds where it is now. */
  void hold();
}
