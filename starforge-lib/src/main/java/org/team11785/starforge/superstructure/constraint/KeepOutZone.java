package org.team11785.starforge.superstructure.constraint;

import org.team11785.starforge.superstructure.SafetyConstraint;
import org.team11785.starforge.superstructure.SuperstructureJoint;

/**
 * A box in the space of two joints that the superstructure must never enter, such as the (elevator
 * height, pivot angle) pairs where the dispenser hits the bumper. A move is blocked when the range
 * it sweeps, together with the range the other joint occupies, overlaps the box. Edges on the box's
 * border are allowed.
 */
public class KeepOutZone implements SafetyConstraint {
  private final String name;
  private final SuperstructureJoint first;
  private final ZoneRange firstRange;
  private final SuperstructureJoint second;
  private final ZoneRange secondRange;

  public KeepOutZone(
      String name,
      SuperstructureJoint first,
      ZoneRange firstRange,
      SuperstructureJoint second,
      ZoneRange secondRange) {
    this.name = name;
    this.first = first;
    this.firstRange = firstRange;
    this.second = second;
    this.secondRange = secondRange;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public boolean blocks(SuperstructureJoint moving, double goal) {
    if (moving == first) {
      return sweepsInto(moving, goal, firstRange) && occupies(second, secondRange);
    }
    if (moving == second) {
      return sweepsInto(moving, goal, secondRange) && occupies(first, firstRange);
    }
    return false;
  }

  private static boolean sweepsInto(SuperstructureJoint moving, double goal, ZoneRange range) {
    return range.overlaps(
        JointSpan.lowestOnTheWay(moving, goal), JointSpan.highestOnTheWay(moving, goal));
  }

  private static boolean occupies(SuperstructureJoint other, ZoneRange range) {
    return range.overlaps(JointSpan.lowest(other), JointSpan.highest(other));
  }
}
