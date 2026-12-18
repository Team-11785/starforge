package org.team11785.starforge.superstructure;

/**
 * A safety rule checked before a joint is sent to a goal. While a rule blocks, the joint is not
 * commanded and the superstructure logs the rule's name as {@code BlockedBy}. Rules read the other
 * joints' positions and goals, so a joint already sent somewhere counts as being on its way there.
 */
public interface SafetyConstraint {
  String name();

  boolean blocks(SuperstructureJoint moving, double goal);
}
