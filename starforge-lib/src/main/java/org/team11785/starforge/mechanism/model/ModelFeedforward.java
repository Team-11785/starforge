package org.team11785.starforge.mechanism.model;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismGains;

/**
 * Feedforward predicted from the motor model, in mechanism units.
 *
 * @param kG volts to hold against gravity (at horizontal for an arm)
 * @param kV volts per unit/s
 * @param kA volts per unit/s²
 */
public record ModelFeedforward(double kG, double kV, double kA) {
  private static final double NO_BACK_EMF_TERM = 0.0;

  /**
   * Full gains: the model's feedforward plus the feedback and friction terms tuned on the robot.
   */
  public MechanismGains withFeedback(double kP, double kD, double kS) {
    return new MechanismGains(kP, kD, kS, kG, kV, kA);
  }

  /**
   * The same feedforward for torque-current control, in stator amps per motor: kG and kA divided by
   * one motor's winding resistance, and no kV, because the current loop already cancels back-EMF.
   */
  public ModelFeedforward inTorqueCurrent(Gearbox gearbox) {
    double ohmsPerMotor = gearbox.motor().rOhms;
    return new ModelFeedforward(kG / ohmsPerMotor, NO_BACK_EMF_TERM, kA / ohmsPerMotor);
  }
}
