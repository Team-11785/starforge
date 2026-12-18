package org.team11785.starforge.mechanism.model;

import org.team11785.starforge.mechanism.config.MechanismGains;

/**
 * Feedforward predicted from the motor model, in mechanism units.
 *
 * @param kG volts to hold against gravity (at horizontal for an arm)
 * @param kV volts per unit/s
 * @param kA volts per unit/s²
 */
public record ModelFeedforward(double kG, double kV, double kA) {

  /**
   * Full gains: the model's feedforward plus the feedback and friction terms tuned on the robot.
   */
  public MechanismGains withFeedback(double kP, double kD, double kS) {
    return new MechanismGains(kP, kD, kS, kG, kV, kA);
  }
}
