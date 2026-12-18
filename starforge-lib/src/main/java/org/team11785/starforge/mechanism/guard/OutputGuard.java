package org.team11785.starforge.mechanism.guard;

/** Decides whether a mechanism may drive in a direction this loop. */
public interface OutputGuard {
  /**
   * @param direction positive toward the forward end, negative toward the reverse end
   */
  boolean blocks(double direction);

  /** The volts allowed: zero when they push toward a blocked end. */
  default double allowedVolts(double volts) {
    return blocks(volts) ? 0.0 : volts;
  }
}
