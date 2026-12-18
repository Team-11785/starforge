package org.team11785.starforge.mechanism.sim;

/**
 * Friction in the simulated mechanism, given as the motor volts it costs, the same way kS is.
 * Coulomb friction also holds the mechanism still (stiction) while the net drive is smaller than
 * it.
 *
 * @param coulombVolts constant friction against the direction of motion
 * @param viscousVoltsPerUnitPerSecond friction that grows with speed
 */
public record SimFriction(double coulombVolts, double viscousVoltsPerUnitPerSecond) {
  public static final SimFriction NONE = new SimFriction(0.0, 0.0);
}
