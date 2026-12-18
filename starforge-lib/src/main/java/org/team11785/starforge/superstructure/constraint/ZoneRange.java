package org.team11785.starforge.superstructure.constraint;

/**
 * One side of a keep-out box, in a joint's units.
 *
 * @param minimum lower edge (allowed to touch)
 * @param maximum upper edge (allowed to touch)
 */
public record ZoneRange(double minimum, double maximum) {
  /** Whether [low, high] reaches strictly inside this range. */
  public boolean overlaps(double low, double high) {
    return high > minimum && low < maximum;
  }
}
