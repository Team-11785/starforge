package org.team11785.starforge.superstructure.constraint;

import org.team11785.starforge.superstructure.SafetyConstraint;
import org.team11785.starforge.superstructure.SuperstructureJoint;

/**
 * A box in two joints' space that is dangerous only while the carrier moves through it: standing
 * still inside is allowed. Manta's dispenser may sit at 0° with the elevator at L1, but must point
 * down while the carriage travels above the cross members. So the guarded joint may not sweep into
 * its range while the carrier is in, or heading into, its range and has not settled at its goal;
 * and the carrier may not start a move that sweeps its range while the guarded joint is in, or
 * heading into, its range. Edges on the box's border are allowed. Plan edges so the guarded joint
 * leaves the box first and enters it last; this rule blocks any plan that does not.
 */
public class KeepOutWhileMoving implements SafetyConstraint {
  private final String name;
  private final SuperstructureJoint carrier;
  private final ZoneRange carrierRange;
  private final SuperstructureJoint guarded;
  private final ZoneRange guardedRange;

  public KeepOutWhileMoving(
      String name,
      SuperstructureJoint carrier,
      ZoneRange carrierRange,
      SuperstructureJoint guarded,
      ZoneRange guardedRange) {
    this.name = name;
    this.carrier = carrier;
    this.carrierRange = carrierRange;
    this.guarded = guarded;
    this.guardedRange = guardedRange;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public boolean blocks(SuperstructureJoint moving, double goal) {
    if (moving == carrier) {
      return carrierWouldMoveThroughTheBox(goal);
    }
    if (moving == guarded) {
      return guardedWouldEnterWhileCarrierMoves(goal);
    }
    return false;
  }

  private boolean carrierWouldMoveThroughTheBox(double goal) {
    return !isSettledAt(carrier, goal)
        && JointSweep.sweepsInto(carrier, goal, carrierRange)
        && JointSweep.occupies(guarded, guardedRange);
  }

  private boolean guardedWouldEnterWhileCarrierMoves(double goal) {
    return JointSweep.sweepsInto(guarded, goal, guardedRange)
        && JointSweep.occupies(carrier, carrierRange)
        && !carrier.atGoal();
  }

  /** Re-sending the goal a settled joint already holds does not move it. */
  private static boolean isSettledAt(SuperstructureJoint joint, double goal) {
    return joint.atGoal() && joint.goal() == goal;
  }
}
