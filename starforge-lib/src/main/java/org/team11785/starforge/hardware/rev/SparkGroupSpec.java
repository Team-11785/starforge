package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * What a {@link SparkMotorGroup} needs besides its configuration.
 *
 * @param role names the motors in alerts, for example {@code "Elevator"}
 * @param feedback the encoder the leader reports and closes its loop on
 * @param softLimits the configured soft limits, which homing turns off for its request
 */
public record SparkGroupSpec(
    String role,
    MotorGroupConfig motors,
    SparkHardware hardware,
    SparkFeedbackSensor feedback,
    SoftLimits softLimits) {

  /** A roller or flywheel: motor encoder, no soft limits. */
  public static SparkGroupSpec spinning(
      String role, MotorGroupConfig motors, SparkHardware hardware) {
    return new SparkGroupSpec(
        role, motors, hardware, SparkFeedbackSensor.MOTOR_ENCODER, SoftLimits.UNLIMITED);
  }
}
