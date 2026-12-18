package org.team11785.starforge.superstructure.constraint;

import org.team11785.starforge.superstructure.SuperstructureJoint;

/** Whether a joint's move, or the range it occupies soon, reaches inside a zone range. */
final class JointSweep {
  private JointSweep() {}

  static boolean sweepsInto(SuperstructureJoint moving, double goal, ZoneRange range) {
    return range.overlaps(
        JointSpan.lowestOnTheWay(moving, goal), JointSpan.highestOnTheWay(moving, goal));
  }

  static boolean occupies(SuperstructureJoint other, ZoneRange range) {
    return range.overlaps(JointSpan.lowest(other), JointSpan.highest(other));
  }
}
