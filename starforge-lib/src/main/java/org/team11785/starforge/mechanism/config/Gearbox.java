package org.team11785.starforge.mechanism.config;

import edu.wpi.first.math.system.plant.DCMotor;

/**
 * The motors driving a mechanism and the reduction between them and the output.
 *
 * @param motor the model of one motor, for example {@code DCMotor.getKrakenX60Foc(1)}
 * @param motorCount how many of those motors drive the output together
 * @param reduction motor rotations per output rotation (greater than 1 is a reduction)
 */
public record Gearbox(DCMotor motor, int motorCount, double reduction) {

  /** The model of every motor together, as WPILib's sims and the model math expect. */
  public DCMotor combinedMotors() {
    return new DCMotor(
        motor.nominalVoltageVolts,
        motor.stallTorqueNewtonMeters,
        motor.stallCurrentAmps,
        motor.freeCurrentAmps,
        motor.freeSpeedRadPerSec,
        motorCount);
  }
}
