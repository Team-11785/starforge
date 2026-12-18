package org.team11785.starforge.mechanism.model;

/** The feedforward a position controller adds to its feedback, in its output unit. */
public interface PositionFeedforward {
  /**
   * @param measuredPosition where the mechanism is, which sets the gravity load
   * @param velocity the target velocity
   * @param acceleration the target acceleration
   */
  double output(double measuredPosition, double velocity, double acceleration);
}
