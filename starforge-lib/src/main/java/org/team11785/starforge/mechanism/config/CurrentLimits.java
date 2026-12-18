package org.team11785.starforge.mechanism.config;

/**
 * Current limits applied to each motor of a mechanism.
 *
 * @param statorAmpsPerMotor the limit on motor (torque) current, also the torque-current peak
 * @param supplyAmpsPerMotor the limit on current drawn from the battery
 * @param supplyLowerAmpsPerMotor the supply limit once {@code supplyAmpsPerMotor} has been active
 *     for {@code supplyLowerTimeSeconds} (6328: 80 A, then 40 A after 1.5 s)
 * @param supplyLowerTimeSeconds how long the supply limit may be active before it drops to the
 *     lower limit; 0 turns the lower limit off
 */
public record CurrentLimits(
    double statorAmpsPerMotor,
    double supplyAmpsPerMotor,
    double supplyLowerAmpsPerMotor,
    double supplyLowerTimeSeconds) {
  private static final double NO_LOWER_LIMIT_TIME = 0.0;

  /** Stator and supply limits with no lower supply limit. */
  public CurrentLimits(double statorAmpsPerMotor, double supplyAmpsPerMotor) {
    this(statorAmpsPerMotor, supplyAmpsPerMotor, supplyAmpsPerMotor, NO_LOWER_LIMIT_TIME);
  }

  public boolean hasSupplyLowerLimit() {
    return supplyLowerTimeSeconds > NO_LOWER_LIMIT_TIME
        && supplyLowerAmpsPerMotor < supplyAmpsPerMotor;
  }
}
