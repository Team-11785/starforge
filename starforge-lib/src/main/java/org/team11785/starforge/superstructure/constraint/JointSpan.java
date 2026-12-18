package org.team11785.starforge.superstructure.constraint;

import org.team11785.starforge.superstructure.SuperstructureJoint;

/**
 * The range a joint may occupy soon: from where it is to the goal it was sent to. A joint with no
 * goal occupies only where it is.
 */
final class JointSpan {
  private JointSpan() {}

  static double lowest(SuperstructureJoint joint) {
    return Double.isNaN(joint.goal()) ? joint.position() : Math.min(joint.position(), joint.goal());
  }

  static double highest(SuperstructureJoint joint) {
    return Double.isNaN(joint.goal()) ? joint.position() : Math.max(joint.position(), joint.goal());
  }

  static double lowestOnTheWay(SuperstructureJoint joint, double goal) {
    return Math.min(joint.position(), goal);
  }

  static double highestOnTheWay(SuperstructureJoint joint, double goal) {
    return Math.max(joint.position(), goal);
  }
}
